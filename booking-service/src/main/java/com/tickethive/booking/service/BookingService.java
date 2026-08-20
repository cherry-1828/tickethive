package com.tickethive.booking.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tickethive.booking.cache.CacheKeys;
import com.tickethive.booking.cache.RedisCacheAside;
import com.tickethive.booking.client.ShowServiceClient;
import com.tickethive.booking.domain.Booking;
import com.tickethive.booking.domain.BookingStatus;
import com.tickethive.booking.domain.PaymentIdempotency;
import com.tickethive.booking.dto.CreateBookingRequest;
import com.tickethive.booking.dto.SeatView;
import com.tickethive.booking.dto.ShowDetails;
import com.tickethive.booking.dto.TicketResponse;
import com.tickethive.booking.exception.BadRequestException;
import com.tickethive.booking.exception.ConflictException;
import com.tickethive.booking.exception.ForbiddenException;
import com.tickethive.booking.exception.NotFoundException;
import com.tickethive.booking.exception.PaymentFailedException;
import com.tickethive.booking.kafka.BookingEventPublisher;
import com.tickethive.booking.repo.AppUserRepository;
import com.tickethive.booking.repo.BookingRepository;
import com.tickethive.booking.repo.PaymentIdempotencyRepository;
import com.tickethive.booking.security.AuthUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingService.class);

    private final BookingRepository bookingRepository;
    private final AppUserRepository userRepository;
    private final PaymentIdempotencyRepository idempotencyRepository;
    private final ShowServiceClient showServiceClient;
    private final BookingEventPublisher eventPublisher;
    private final RedisCacheAside cache;
    private final RateLimitService rateLimitService;
    private final ObjectMapper objectMapper;
    private final int holdDurationMinutes;

    public BookingService(
            BookingRepository bookingRepository,
            AppUserRepository userRepository,
            PaymentIdempotencyRepository idempotencyRepository,
            ShowServiceClient showServiceClient,
            BookingEventPublisher eventPublisher,
            RedisCacheAside cache,
            RateLimitService rateLimitService,
            ObjectMapper objectMapper,
            @Value("${tickethive.hold.duration-minutes}") int holdDurationMinutes
    ) {
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.idempotencyRepository = idempotencyRepository;
        this.showServiceClient = showServiceClient;
        this.eventPublisher = eventPublisher;
        this.cache = cache;
        this.rateLimitService = rateLimitService;
        this.objectMapper = objectMapper;
        this.holdDurationMinutes = holdDurationMinutes;
    }

    @Transactional
    public TicketResponse createHold(AuthUser user, CreateBookingRequest request) {
        rateLimitService.checkHold(user.id());
        ShowDetails show = showServiceClient.getShow(request.showId());
        Instant now = Instant.now();
        Instant expiresAt = now.plus(holdDurationMinutes, ChronoUnit.MINUTES);

        Booking booking = new Booking();
        booking.setUserId(user.id());
        booking.setUserEmail(user.email());
        booking.setShowId(request.showId());
        booking.setStatus(BookingStatus.HOLD);
        booking.setHoldExpiresAt(expiresAt);
        booking.setAmount(show.price().multiply(BigDecimal.valueOf(request.seatIds().size())));
        booking.setCreatedAt(now);
        booking = bookingRepository.saveAndFlush(booking);
        booking.addSeats(request.seatIds());
        bookingRepository.saveAndFlush(booking);

        try {
            showServiceClient.holdSeats(request.showId(), booking.getId(), request.seatIds(), expiresAt);
        } catch (ConflictException ex) {
            booking.setStatus(BookingStatus.CANCELLED);
            bookingRepository.save(booking);
            evictBooking(booking);
            throw ex;
        } catch (RuntimeException ex) {
            booking.setStatus(BookingStatus.CANCELLED);
            bookingRepository.save(booking);
            evictBooking(booking);
            throw ex;
        }

        evictBooking(booking);
        log.info("Created HOLD booking {} for {} (expires {})", booking.getId(), booking.getUserEmail(), expiresAt);
        return toTicket(booking);
    }

    @Transactional
    public TicketResponse pay(AuthUser user, UUID bookingId, String idempotencyKey) {
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            var existing = idempotencyRepository.findById(idempotencyKey.trim());
            if (existing.isPresent()) {
                PaymentIdempotency row = existing.get();
                if (!row.getUserId().equals(user.id())) {
                    throw new ForbiddenException("This payment key belongs to another account");
                }
                try {
                    return objectMapper.readValue(row.getResponseJson(), TicketResponse.class);
                } catch (JsonProcessingException ex) {
                    log.warn("Could not read idempotent pay response: {}", ex.getMessage());
                }
            }
        }

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found: " + bookingId));
        assertOwner(user, booking);

        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            return toTicket(booking);
        }
        if (booking.getStatus() != BookingStatus.HOLD) {
            throw new BadRequestException("Booking cannot be paid in status " + booking.getStatus());
        }
        if (booking.getHoldExpiresAt() != null && Instant.now().isAfter(booking.getHoldExpiresAt())) {
            expireOne(booking);
            throw new BadRequestException("Hold expired. Please select seats again.");
        }
        if (booking.getUserEmail().toLowerCase().contains("fail")) {
            throw new PaymentFailedException("Payment failed");
        }

        showServiceClient.confirmHold(booking.getShowId(), booking.getId());
        booking.setStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(booking);
        eventPublisher.publishConfirmed(booking);
        evictBooking(booking);
        TicketResponse ticket = toTicket(booking);
        storeIdempotency(idempotencyKey, user.id(), booking.getId(), ticket);
        log.info("Booking {} confirmed for {}", booking.getId(), booking.getUserEmail());
        return ticket;
    }

    @Transactional(readOnly = true)
    public TicketResponse getMine(AuthUser user, UUID bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found: " + bookingId));
        assertOwner(user, booking);
        return toTicket(booking);
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> listMine(AuthUser user) {
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(user.id()).stream()
                .map(this::toTicket)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> listAll() {
        return bookingRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toTicket)
                .toList();
    }

    void expireOne(Booking booking) {
        showServiceClient.releaseHold(booking.getShowId(), booking.getId());
        booking.setStatus(BookingStatus.EXPIRED);
        bookingRepository.save(booking);
        evictBooking(booking);
        log.info("Expired booking {}", booking.getId());
    }

    private void assertOwner(AuthUser user, Booking booking) {
        if (booking.getUserId() != null && !booking.getUserId().equals(user.id())) {
            throw new ForbiddenException("This booking belongs to another account");
        }
    }

    private TicketResponse toTicket(Booking booking) {
        ShowDetails show = showServiceClient.getShow(booking.getShowId());
        List<SeatView> seats = showServiceClient.listSeats(booking.getShowId());
        List<UUID> seatIds = booking.seatIds();
        List<String> labels = seats.stream()
                .filter(seat -> seatIds.contains(seat.id()))
                .map(SeatView::label)
                .toList();
        String userName = booking.getUserId() == null
                ? booking.getUserEmail()
                : userRepository.findById(booking.getUserId()).map(u -> u.getDisplayName()).orElse(booking.getUserEmail());
        return new TicketResponse(
                booking.getId(),
                booking.getUserId(),
                booking.getUserEmail(),
                userName,
                booking.getShowId(),
                show.movieId(),
                show.movieTitle(),
                show.screenName(),
                show.startAt(),
                labels.isEmpty() ? seatIds.stream().map(UUID::toString).toList() : labels,
                seatIds,
                booking.getStatus(),
                booking.getHoldExpiresAt(),
                booking.getAmount(),
                booking.getCreatedAt()
        );
    }

    private void storeIdempotency(String key, UUID userId, UUID bookingId, TicketResponse ticket) {
        if (key == null || key.isBlank()) {
            return;
        }
        try {
            PaymentIdempotency row = new PaymentIdempotency();
            row.setIdempotencyKey(key.trim());
            row.setUserId(userId);
            row.setBookingId(bookingId);
            row.setResponseJson(objectMapper.writeValueAsString(ticket));
            row.setCreatedAt(Instant.now());
            idempotencyRepository.save(row);
        } catch (Exception ex) {
            log.warn("Could not store pay idempotency key {}: {}", key, ex.getMessage());
        }
    }

    private void evictBooking(Booking booking) {
        if (booking.getUserId() != null) {
            cache.evictAfterCommit(
                    CacheKeys.booking(booking.getId()),
                    CacheKeys.bookingsByUser(booking.getUserId()),
                    CacheKeys.allBookings()
            );
        } else {
            cache.evictAfterCommit(CacheKeys.booking(booking.getId()), CacheKeys.allBookings());
        }
    }
}
