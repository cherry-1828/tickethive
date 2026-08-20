package com.tickethive.booking.dto;

import com.tickethive.booking.domain.AppUser;
import com.tickethive.booking.domain.UserRole;

import java.time.Instant;
import java.util.UUID;

public record UserSummary(
        UUID id,
        String email,
        String displayName,
        UserRole role,
        Instant createdAt
) {
    public static UserSummary from(AppUser user) {
        return new UserSummary(user.getId(), user.getEmail(), user.getDisplayName(), user.getRole(), user.getCreatedAt());
    }
}
