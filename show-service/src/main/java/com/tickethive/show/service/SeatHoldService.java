package com.tickethive.show.service;

import com.tickethive.show.cache.CacheKeys;
import com.tickethive.show.cache.RedisCacheAside;
import com.tickethive.show.domain.Seat;
import com.tickethive.show.domain.SeatStatus;
import com.tickethive.show.dto.HoldRequest;
import com.tickethive.show.dto.HoldResponse;
import com.tickethive.show.exception.BadRequestException;
import com.tickethive.show.exception.ConflictException;
import com.tickethive.show.exception.NotFoundException;
import com.tickethive.show.repo.SeatRepository;
import com.tickethive.show.repo.ShowRepository;
import jakarta.persistence.OptimisticLockException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class SeatHoldService {

    private static final Logger log = LoggerFactory.getLogger(SeatHoldService.class);

    private final ShowRepository showRepository;
    private final SeatRepository seatRepository;
    private final RedisCacheAside cache;

    public SeatHoldService(ShowRepository showRepository, SeatRepository seatRepository, RedisCacheAside cache) {
        this.showRepository = showRepository;
        this.seatRepository = seatRepository;
        this.cache = cache;
    }

    @Transactional
    public HoldResponse holdSeats(UUID showId, HoldRequest request) {
        ensureShowExists(showId);
        List<Seat> seats = loadSeats(request.seatIds());
        for (Seat seat : seats) {
            if (!showId.equals(seat.getShowId())) {
                throw new BadRequestException("Seat " + seat.getId() + " does not belong to this show");
            }
            if (seat.getStatus() != SeatStatus.AVAILABLE) {
                throw new ConflictException("Seat already taken");
            }
            seat.setStatus(SeatStatus.HELD);
            seat.setHoldId(request.bookingId());
            seat.setHoldExpiresAt(request.expiresAt());
        }
        persistWithOptimisticLock(seats);
        cache.evictAfterCommit(CacheKeys.seats(showId));
        log.info("Held {} seats for booking {} on show {}", seats.size(), request.bookingId(), showId);
        return new HoldResponse(request.bookingId(), showId, request.seatIds(), request.expiresAt());
    }

    @Transactional
    public void confirmHold(UUID showId, UUID holdId) {
        ensureShowExists(showId);
        List<Seat> seats = seatRepository.findByHoldIdAndStatus(holdId, SeatStatus.HELD);
        if (seats.isEmpty()) {
            throw new NotFoundException("No held seats found for hold " + holdId);
        }
        for (Seat seat : seats) {
            if (!showId.equals(seat.getShowId())) {
                throw new BadRequestException("Hold does not belong to this show");
            }
            seat.setStatus(SeatStatus.BOOKED);
            seat.setHoldExpiresAt(null);
        }
        persistWithOptimisticLock(seats);
        cache.evictAfterCommit(CacheKeys.seats(showId));
        log.info("Confirmed hold {} on show {} ({} seats booked)", holdId, showId, seats.size());
    }

    @Transactional
    public void releaseHold(UUID showId, UUID holdId) {
        ensureShowExists(showId);
        List<Seat> seats = seatRepository.findByHoldIdAndStatus(holdId, SeatStatus.HELD);
        for (Seat seat : seats) {
            if (!showId.equals(seat.getShowId())) {
                continue;
            }
            seat.setStatus(SeatStatus.AVAILABLE);
            seat.setHoldId(null);
            seat.setHoldExpiresAt(null);
        }
        if (!seats.isEmpty()) {
            persistWithOptimisticLock(seats);
            cache.evictAfterCommit(CacheKeys.seats(showId));
        }
        log.info("Released hold {} on show {} ({} seats available again)", holdId, showId, seats.size());
    }

    private void ensureShowExists(UUID showId) {
        if (!showRepository.existsById(showId)) {
            throw new NotFoundException("Show not found: " + showId);
        }
    }

    private List<Seat> loadSeats(List<UUID> seatIds) {
        List<Seat> seats = seatRepository.findAllById(seatIds);
        if (seats.size() != seatIds.size()) {
            throw new NotFoundException("One or more seats were not found");
        }
        return seats;
    }

    private void persistWithOptimisticLock(List<Seat> seats) {
        try {
            seatRepository.saveAll(seats);
            seatRepository.flush();
        } catch (OptimisticLockException | ObjectOptimisticLockingFailureException ex) {
            throw new ConflictException("Seat already taken");
        }
    }
}
