package com.careerops.user;

import static org.assertj.core.api.Assertions.assertThat;

import com.careerops.common.time.TimeProvider;
import java.time.Instant;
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
@Import(UserRepositoryIntegrationTest.FixedTimeConfig.class)
class UserRepositoryIntegrationTest {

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

    @Test
    void findsUserByEmailIgnoringCaseAndPopulatesAuditFields() {
        User savedUser = userRepository.save(new User("user@example.com", "hash", "User", UserRole.USER));

        Optional<User> foundUser = userRepository.findByEmailIgnoreCase("USER@EXAMPLE.COM");

        assertThat(foundUser).isPresent();
        assertThat(foundUser.orElseThrow().getId()).isEqualTo(savedUser.getId());
        assertThat(foundUser.orElseThrow().getCreatedAt()).isEqualTo(FIXED_INSTANT);
        assertThat(foundUser.orElseThrow().getUpdatedAt()).isEqualTo(FIXED_INSTANT);
    }

    @TestConfiguration
    static class FixedTimeConfig {

        @Bean
        TimeProvider timeProvider() {
            return () -> FIXED_INSTANT;
        }
    }
}
