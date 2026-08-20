package com.tickethive.booking.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ShowDetails(
        UUID id,
        UUID movieId,
        String movieTitle,
        String screenName,
        Instant startAt,
        BigDecimal price
) {
}
