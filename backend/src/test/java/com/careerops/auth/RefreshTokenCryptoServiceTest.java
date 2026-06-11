package com.careerops.auth;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class RefreshTokenCryptoServiceTest {

    @Test
    void generatesOpaqueTokenHashesDeterministicallyAndCalculatesExpiry() {
        JwtProperties properties = new JwtProperties();
        properties.setAccessSecret("change-me-access-secret-at-least-32-chars");
        properties.setRefreshSecret("change-me-refresh-secret-at-least-32-chars");
        properties.setAccessTtlMinutes(15);
        properties.setRefreshTtlDays(30);

        Instant now = Instant.parse("2026-06-11T12:00:00Z");
        RefreshTokenCryptoService service = new RefreshTokenCryptoService(properties, () -> now);

        String token = service.generateToken();
        String hash = service.hash(token);

        assertThat(token).isNotBlank();
        assertThat(hash).isNotBlank();
        assertThat(service.matches(token, hash)).isTrue();
        assertThat(service.matches("other-token", hash)).isFalse();
        assertThat(service.calculateExpiry()).isEqualTo(now.plusSeconds(30L * 24 * 60 * 60));
    }
}
