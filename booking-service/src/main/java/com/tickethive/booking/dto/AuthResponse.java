package com.tickethive.booking.dto;

public record AuthResponse(String token, UserSummary user) {
}
