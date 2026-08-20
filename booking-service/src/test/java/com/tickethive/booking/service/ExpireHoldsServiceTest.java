package com.tickethive.booking.service;

import com.tickethive.booking.cache.RedisCacheAside;
import com.tickethive.booking.client.ShowServiceClient;
import com.tickethive.booking.domain.Booking;
import com.tickethive.booking.domain.BookingStatus;
import com.tickethive.booking.repo.BookingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExpireHoldsServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private ShowServiceClient showServiceClient;

    @Mock
    private RedisCacheAside cache;

    private ExpireHoldsService expireHoldsService;

    @BeforeEach
    void setUp() {
        expireHoldsService = new ExpireHoldsService(bookingRepository, showServiceClient, cache);
    }

    @Test
    void expiredHoldBecomesExpired() {
        UUID bookingId = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
        UUID showId = UUID.fromString("33333333-3333-3333-3333-333333333333");

        Booking booking = new Booking();
        booking.setId(bookingId);
        booking.setUserEmail("rahul@example.com");
        booking.setShowId(showId);
        booking.setStatus(BookingStatus.HOLD);
        booking.setHoldExpiresAt(Instant.now().minusSeconds(60));
        booking.setAmount(new BigDecimal("250.00"));
        booking.setCreatedAt(Instant.now().minusSeconds(700));

        when(bookingRepository.findByStatusAndHoldExpiresAtBefore(eq(BookingStatus.HOLD), any(Instant.class)))
                .thenReturn(List.of(booking));
        when(bookingRepository.save(booking)).thenReturn(booking);

        int expired = expireHoldsService.expireDueHolds();

        assertEquals(1, expired);
        assertEquals(BookingStatus.EXPIRED, booking.getStatus());
        verify(showServiceClient).releaseHold(showId, bookingId);
        verify(bookingRepository).save(booking);
    }

    @Test
    void doesNotExpireWhenShowServiceReleaseFails() {
        UUID bookingId = UUID.randomUUID();
        UUID showId = UUID.randomUUID();
        Booking booking = new Booking();
        booking.setId(bookingId);
        booking.setShowId(showId);
        booking.setStatus(BookingStatus.HOLD);
        booking.setHoldExpiresAt(Instant.now().minusSeconds(30));

        when(bookingRepository.findByStatusAndHoldExpiresAtBefore(eq(BookingStatus.HOLD), any(Instant.class)))
                .thenReturn(List.of(booking));
        org.mockito.Mockito.doThrow(new RuntimeException("show-service down"))
                .when(showServiceClient)
                .releaseHold(showId, bookingId);

        int expired = expireHoldsService.expireDueHolds();

        assertEquals(0, expired);
        assertEquals(BookingStatus.HOLD, booking.getStatus());
        verify(bookingRepository, never()).save(booking);
    }
}
