package com.careerops.auth;

import static org.assertj.core.api.Assertions.assertThat;

import com.careerops.common.time.TimeProvider;
import com.careerops.user.User;
import com.careerops.user.UserRepository;
import com.careerops.user.UserRole;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
@SpringBootTest
@ActiveProfiles("test")
@Import(RefreshTokenRepositoryIntegrationTest.FixedTimeConfig.class)
class RefreshTokenRepositoryIntegrationTest {

    private static final Instant FIXED_INSTANT = Instant.parse("2026-06-11T12:00:00Z");

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>(DockerImageName.parse("postgres:17-alpine"));

    @DynamicPropertySource
    static void postgresProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Test
    void findsOnlyActiveTokenByHash() {
        User owner = userRepository.save(new User("owner@example.com", "hash", "Owner", UserRole.USER));
        RefreshToken active = refreshTokenRepository.save(
                new RefreshToken(owner.getId(), "active-hash", FIXED_INSTANT.plus(7, ChronoUnit.DAYS))
        );

        RefreshToken revoked = new RefreshToken(owner.getId(), "revoked-hash", FIXED_INSTANT.plus(7, ChronoUnit.DAYS));
        revoked.revoke(FIXED_INSTANT.plus(1, ChronoUnit.HOURS));
        refreshTokenRepository.save(revoked);

        Optional<RefreshToken> foundToken = refreshTokenRepository.findByTokenHashAndRevokedAtIsNullAndExpiresAtAfter(
                active.getTokenHash(),
                FIXED_INSTANT
        );

        assertThat(foundToken).isPresent();
        assertThat(foundToken.orElseThrow().getTokenHash()).isEqualTo("active-hash");
        assertThat(foundToken.orElseThrow().getCreatedAt()).isEqualTo(FIXED_INSTANT);
    }

    @TestConfiguration
    static class FixedTimeConfig {

        @Bean
        TimeProvider timeProvider() {
            return () -> FIXED_INSTANT;
        }
    }
}
