package com.tickethive.booking.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record HoldSeatsRequest(
        UUID bookingId,
        List<UUID> seatIds,
        Instant expiresAt
) {
}
