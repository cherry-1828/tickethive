package com.tickethive.booking.security;

import java.util.UUID;

public record AuthUser(UUID id, String email, String displayName, String role) {
}
