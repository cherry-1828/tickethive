package com.tickethive.show.security;

import java.util.UUID;

public record AuthUser(UUID id, String email, String displayName, String role) {
}
