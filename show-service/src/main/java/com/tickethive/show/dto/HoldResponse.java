package com.tickethive.show.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record HoldResponse(
        UUID holdId,
        UUID showId,
        List<UUID> seatIds,
        Instant expiresAt
) {
}
