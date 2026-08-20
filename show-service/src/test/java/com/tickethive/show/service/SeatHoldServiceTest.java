package com.tickethive.show.service;

import com.tickethive.show.cache.RedisCacheAside;
import com.tickethive.show.domain.Seat;
import com.tickethive.show.domain.SeatStatus;
import com.tickethive.show.dto.HoldRequest;
import com.tickethive.show.exception.ConflictException;
import com.tickethive.show.repo.SeatRepository;
import com.tickethive.show.repo.ShowRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SeatHoldServiceTest {

    @Mock
    private ShowRepository showRepository;

    @Mock
    private SeatRepository seatRepository;

    @Mock
    private RedisCacheAside cache;

    private SeatHoldService seatHoldService;

    private final UUID showId = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private final UUID seatA5 = UUID.fromString("10000000-0000-0000-0000-0000000000a5");

    @BeforeEach
    void setUp() {
        seatHoldService = new SeatHoldService(showRepository, seatRepository, cache);
        when(showRepository.existsById(showId)).thenReturn(true);
    }

    @Test
    void secondHoldOnSameSeatFailsWhenStatusIsNotAvailable() {
        Seat alreadyHeld = availableSeat();
        alreadyHeld.setStatus(SeatStatus.HELD);
        alreadyHeld.setHoldId(UUID.randomUUID());

        when(seatRepository.findAllById(List.of(seatA5))).thenReturn(List.of(alreadyHeld));

        HoldRequest secondUser = new HoldRequest(UUID.randomUUID(), List.of(seatA5), Instant.now().plusSeconds(600));

        ConflictException ex = assertThrows(ConflictException.class, () -> seatHoldService.holdSeats(showId, secondUser));
        assertEquals("Seat already taken", ex.getMessage());
        verify(seatRepository, never()).saveAll(anyList());
    }

    @Test
    void optimisticLockOnSameSeatReturnsConflict() {
        Seat seat = availableSeat();
        when(seatRepository.findAllById(List.of(seatA5))).thenReturn(List.of(seat));
        when(seatRepository.saveAll(anyList())).thenReturn(List.of(seat));
        doThrow(new ObjectOptimisticLockingFailureException(Seat.class, seatA5))
                .when(seatRepository)
                .flush();

        HoldRequest request = new HoldRequest(UUID.randomUUID(), List.of(seatA5), Instant.now().plusSeconds(600));

        ConflictException ex = assertThrows(ConflictException.class, () -> seatHoldService.holdSeats(showId, request));
        assertEquals("Seat already taken", ex.getMessage());
    }

    @Test
    void firstHoldMarksSeatHeld() {
        Seat seat = availableSeat();
        when(seatRepository.findAllById(List.of(seatA5))).thenReturn(List.of(seat));
        when(seatRepository.saveAll(anyList())).thenReturn(List.of(seat));

        UUID bookingId = UUID.randomUUID();
        Instant expiresAt = Instant.now().plusSeconds(600);
        seatHoldService.holdSeats(showId, new HoldRequest(bookingId, List.of(seatA5), expiresAt));

        assertEquals(SeatStatus.HELD, seat.getStatus());
        assertEquals(bookingId, seat.getHoldId());
        assertEquals(expiresAt, seat.getHoldExpiresAt());
        verify(seatRepository).flush();
    }

    private Seat availableSeat() {
        Seat seat = new Seat();
        seat.setId(seatA5);
        seat.setShowId(showId);
        seat.setRowLabel("A");
        seat.setNumber(5);
        seat.setStatus(SeatStatus.AVAILABLE);
        seat.setVersion(0L);
        return seat;
    }
}
