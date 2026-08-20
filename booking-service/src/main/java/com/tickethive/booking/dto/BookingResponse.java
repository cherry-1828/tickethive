package com.tickethive.booking.dto;

import com.tickethive.booking.domain.Booking;
import com.tickethive.booking.domain.BookingStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record BookingResponse(
        UUID id,
        String userEmail,
        UUID showId,
        List<UUID> seatIds,
        BookingStatus status,
        Instant holdExpiresAt,
        BigDecimal amount,
        Instant createdAt
) {
    public static BookingResponse from(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getUserEmail(),
                booking.getShowId(),
                booking.seatIds(),
                booking.getStatus(),
                booking.getHoldExpiresAt(),
                booking.getAmount(),
                booking.getCreatedAt()
        );
    }
}
