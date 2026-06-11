package com.careerops.auth;

import static java.nio.charset.StandardCharsets.UTF_8;

import com.careerops.common.time.TimeProvider;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import org.springframework.stereotype.Service;

@Service
public class RefreshTokenCryptoService {

    private static final int TOKEN_BYTES = 32;

    private final JwtProperties jwtProperties;
    private final TimeProvider timeProvider;
    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenCryptoService(JwtProperties jwtProperties, TimeProvider timeProvider) {
        this.jwtProperties = jwtProperties;
        this.timeProvider = timeProvider;
    }

    public String generateToken() {
        byte[] bytes = new byte[TOKEN_BYTES];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public String hash(String rawToken) {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(messageDigest.digest(rawToken.getBytes(UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 must be available", exception);
        }
    }

    public boolean matches(String rawToken, String hashedToken) {
        return hash(rawToken).equals(hashedToken);
    }

    public Instant calculateExpiry() {
        return timeProvider.now().plus(jwtProperties.getRefreshTtlDays(), ChronoUnit.DAYS);
    }
}
