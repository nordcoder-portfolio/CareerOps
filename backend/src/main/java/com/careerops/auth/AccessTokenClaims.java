package com.careerops.auth;

import com.careerops.user.UserRole;
import java.time.Instant;
import java.util.UUID;

public record AccessTokenClaims(
        UUID userId,
        String email,
        UserRole role,
        Instant issuedAt,
        Instant expiresAt
) {
}
