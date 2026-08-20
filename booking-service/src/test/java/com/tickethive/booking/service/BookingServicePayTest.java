package com.tickethive.booking.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tickethive.booking.cache.RedisCacheAside;
import com.tickethive.booking.client.ShowServiceClient;
import com.tickethive.booking.domain.Booking;
import com.tickethive.booking.domain.BookingStatus;
import com.tickethive.booking.dto.ShowDetails;
import com.tickethive.booking.dto.TicketResponse;
import com.tickethive.booking.exception.PaymentFailedException;
import com.tickethive.booking.kafka.BookingEventPublisher;
import com.tickethive.booking.repo.AppUserRepository;
import com.tickethive.booking.repo.BookingRepository;
import com.tickethive.booking.repo.PaymentIdempotencyRepository;
import com.tickethive.booking.security.AuthUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingServicePayTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private AppUserRepository userRepository;

    @Mock
    private PaymentIdempotencyRepository idempotencyRepository;

    @Mock
    private ShowServiceClient showServiceClient;

    @Mock
    private BookingEventPublisher eventPublisher;

    @Mock
    private RedisCacheAside cache;

    @Mock
    private RateLimitService rateLimitService;

    private BookingService bookingService;

    private final UUID bookingId = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    private final UUID showId = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private final UUID userId = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private final AuthUser rahul = new AuthUser(userId, "rahul@example.com", "Rahul Mehta", "USER");

    @BeforeEach
    void setUp() {
        bookingService = new BookingService(
                bookingRepository,
                userRepository,
                idempotencyRepository,
                showServiceClient,
                eventPublisher,
                cache,
                rateLimitService,
                new ObjectMapper(),
                10
        );
    }

    @Test
    void payingAlreadyConfirmedBookingIsIdempotent() {
        Booking booking = holdBooking("rahul@example.com");
        booking.setStatus(BookingStatus.CONFIRMED);
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        when(showServiceClient.getShow(showId)).thenReturn(showDetails());
        when(showServiceClient.listSeats(showId)).thenReturn(List.of());
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        TicketResponse response = bookingService.pay(rahul, bookingId, null);

        assertEquals(BookingStatus.CONFIRMED, response.status());
        verify(showServiceClient, never()).confirmHold(showId, bookingId);
        verify(eventPublisher, never()).publishConfirmed(booking);
    }

    @Test
    void paymentFailsWhenEmailContainsFail() {
        AuthUser failUser = new AuthUser(userId, "fail.user@example.com", "Fail User", "USER");
        Booking booking = holdBooking("fail.user@example.com");
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));

        assertThrows(PaymentFailedException.class, () -> bookingService.pay(failUser, bookingId, null));
        verify(showServiceClient, never()).confirmHold(showId, bookingId);
    }

    private Booking holdBooking(String email) {
        Booking booking = new Booking();
        booking.setId(bookingId);
        booking.setUserId(userId);
        booking.setUserEmail(email);
        booking.setShowId(showId);
        booking.setStatus(BookingStatus.HOLD);
        booking.setHoldExpiresAt(Instant.now().plusSeconds(600));
        booking.setAmount(new BigDecimal("250.00"));
        booking.setCreatedAt(Instant.now());
        return booking;
    }

    private ShowDetails showDetails() {
        return new ShowDetails(showId, UUID.randomUUID(), "Inception", "Screen 1", Instant.now(), new BigDecimal("250.00"));
    }
}
