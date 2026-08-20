package com.tickethive.booking.kafka;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record BookingConfirmedEvent(
        UUID bookingId,
        String userEmail,
        UUID showId,
        List<UUID> seatIds,
        BigDecimal amount,
        Instant confirmedAt
) {
}
