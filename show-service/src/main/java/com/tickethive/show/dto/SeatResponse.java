package com.tickethive.show.dto;

import com.tickethive.show.domain.Seat;
import com.tickethive.show.domain.SeatStatus;

import java.time.Instant;
import java.util.UUID;

public record SeatResponse(
        UUID id,
        UUID showId,
        String rowLabel,
        Integer number,
        String label,
        SeatStatus status,
        UUID holdId,
        Instant holdExpiresAt
) {
    public static SeatResponse from(Seat seat) {
        return new SeatResponse(
                seat.getId(),
                seat.getShowId(),
                seat.getRowLabel(),
                seat.getNumber(),
                seat.label(),
                seat.getStatus(),
                seat.getHoldId(),
                seat.getHoldExpiresAt()
        );
    }
}
