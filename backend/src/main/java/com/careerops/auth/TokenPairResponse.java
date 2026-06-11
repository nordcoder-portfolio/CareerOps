package com.careerops.auth;

public record TokenPairResponse(
        String accessToken,
        String refreshToken
) {
}
