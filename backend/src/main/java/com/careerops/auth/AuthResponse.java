package com.careerops.auth;

public record AuthResponse(
        UserResponse user,
        String accessToken,
        String refreshToken
) {
}
