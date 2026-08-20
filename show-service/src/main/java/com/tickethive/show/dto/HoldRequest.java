package com.tickethive.show.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record HoldRequest(
        @NotNull UUID bookingId,
        @NotEmpty List<UUID> seatIds,
        @NotNull Instant expiresAt
) {
}
