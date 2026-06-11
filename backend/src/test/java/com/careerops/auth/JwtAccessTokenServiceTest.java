package com.careerops.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.careerops.common.time.TimeProvider;
import com.careerops.user.User;
import com.careerops.user.UserRole;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;

class JwtAccessTokenServiceTest {

    @Test
    void createsAndParsesAccessToken() {
        Instant now = Instant.parse("2026-06-11T12:00:00Z");
        JwtProperties properties = jwtProperties();
        JwtEncoder encoder = new AuthConfiguration().jwtEncoder(properties);
        JwtAccessTokenService service = new JwtAccessTokenService(
                encoder,
                new AuthConfiguration().jwtDecoder(properties, Clock.fixed(now, ZoneOffset.UTC)),
                properties,
                () -> now
        );

        User user = new User("user@example.com", "hash", "User", UserRole.USER);
        setUserId(user, "5a8d0d3a-45f6-438c-b9cb-4adcb1f9321b");

        String token = service.createAccessToken(user);
        AccessTokenClaims claims = service.parse(token);

        assertThat(claims.userId()).isEqualTo(user.getId());
        assertThat(claims.email()).isEqualTo("user@example.com");
        assertThat(claims.role()).isEqualTo(UserRole.USER);
        assertThat(claims.issuedAt()).isEqualTo(now);
        assertThat(claims.expiresAt()).isEqualTo(now.plusSeconds(15 * 60));
    }

    @Test
    void rejectsTokenWithWrongTypeClaim() {
        Instant now = Instant.parse("2026-06-11T12:00:00Z");
        JwtProperties properties = jwtProperties();
        AuthConfiguration configuration = new AuthConfiguration();
        JwtEncoder encoder = configuration.jwtEncoder(properties);
        JwtAccessTokenService service = new JwtAccessTokenService(
                encoder,
                configuration.jwtDecoder(properties, Clock.fixed(now, ZoneOffset.UTC)),
                properties,
                () -> now
        );

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject("5a8d0d3a-45f6-438c-b9cb-4adcb1f9321b")
                .claim("email", "user@example.com")
                .claim("role", "USER")
                .claim("type", "refresh")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(900))
                .build();

        String token = encoder.encode(
                JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)
        ).getTokenValue();

        assertThatThrownBy(() -> service.parse(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void rejectsExpiredToken() {
        Instant issuedAt = Instant.parse("2026-06-11T12:00:00Z");
        Instant validationTime = issuedAt.plusSeconds(901);
        JwtProperties properties = jwtProperties();
        AuthConfiguration configuration = new AuthConfiguration();
        JwtEncoder encoder = configuration.jwtEncoder(properties);
        JwtAccessTokenService issuer = new JwtAccessTokenService(
                encoder,
                configuration.jwtDecoder(properties, Clock.fixed(issuedAt, ZoneOffset.UTC)),
                properties,
                () -> issuedAt
        );
        JwtAccessTokenService validator = new JwtAccessTokenService(
                encoder,
                configuration.jwtDecoder(properties, Clock.fixed(validationTime, ZoneOffset.UTC)),
                properties,
                () -> validationTime
        );

        User user = new User("user@example.com", "hash", "User", UserRole.USER);
        setUserId(user, "5a8d0d3a-45f6-438c-b9cb-4adcb1f9321b");

        String token = issuer.createAccessToken(user);

        assertThatThrownBy(() -> validator.parse(token)).isInstanceOf(JwtException.class);
    }

    private static JwtProperties jwtProperties() {
        JwtProperties properties = new JwtProperties();
        properties.setAccessSecret("change-me-access-secret-at-least-32-chars");
        properties.setRefreshSecret("change-me-refresh-secret-at-least-32-chars");
        properties.setAccessTtlMinutes(15);
        properties.setRefreshTtlDays(30);
        return properties;
    }

    private static void setUserId(User user, String id) {
        try {
            var field = User.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(user, java.util.UUID.fromString(id));
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
