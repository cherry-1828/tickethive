package com.tickethive.booking.dto;

import com.tickethive.booking.domain.BookingStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TicketResponse(
        UUID id,
        UUID userId,
        String userEmail,
        String userName,
        UUID showId,
        UUID movieId,
        String movieTitle,
        String screenName,
        Instant startAt,
        List<String> seatLabels,
        List<UUID> seatIds,
        BookingStatus status,
        Instant holdExpiresAt,
        BigDecimal amount,
        Instant createdAt
) {
}
