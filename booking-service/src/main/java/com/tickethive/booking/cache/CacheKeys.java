package com.tickethive.booking.cache;

import java.util.UUID;

public final class CacheKeys {

    private CacheKeys() {
    }

    public static String booking(UUID bookingId) {
        return "tickethive:booking:" + bookingId;
    }

    public static String bookingsByUser(UUID userId) {
        return "tickethive:bookings:user:" + userId;
    }

    public static String bookingsByEmail(String email) {
        return "tickethive:bookings:email:" + email.trim().toLowerCase();
    }

    public static String allBookings() {
        return "tickethive:bookings:all";
    }
}
