package com.careerops.auth;

public class RefreshTokenFailureException extends RuntimeException {

    private final String code;

    public RefreshTokenFailureException(String code) {
        super("Invalid refresh token.");
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
