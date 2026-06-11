package com.careerops.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.careerops.CareerOpsApplication;
import com.careerops.common.time.TimeProvider;
import com.careerops.common.web.RequestIdFilter;
import com.careerops.user.User;
import com.careerops.user.UserRepository;
import com.careerops.user.UserRole;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
@SpringBootTest(classes = CareerOpsApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(AuthApiIntegrationTest.FixedTimeConfig.class)
class AuthApiIntegrationTest {

    private static final Instant FIXED_INSTANT = Instant.parse("2026-06-11T12:00:00Z");
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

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
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtAccessTokenService jwtAccessTokenService;

    @Autowired
    private RefreshTokenCryptoService refreshTokenCryptoService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        refreshTokenRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void registerCreatesUserWithHashedPasswordAndTokens() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "Anna@Example.com",
                                  "password": "strong-password",
                                  "displayName": "Anna"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.user.email").value("anna@example.com"))
                .andExpect(jsonPath("$.user.displayName").value("Anna"))
                .andExpect(jsonPath("$.user.role").value("USER"))
                .andExpect(jsonPath("$.user.createdAt").value(FIXED_INSTANT.toString()))
                .andExpect(jsonPath("$.user.updatedAt").value(FIXED_INSTANT.toString()))
                .andExpect(jsonPath("$.accessToken").isString())
                .andExpect(jsonPath("$.refreshToken").isString())
                .andExpect(jsonPath("$.user.passwordHash").doesNotExist());

        User savedUser = userRepository.findByEmailIgnoreCase("anna@example.com").orElseThrow();

        assertThat(savedUser.getRole()).isEqualTo(UserRole.USER);
        assertThat(savedUser.getPasswordHash()).isNotEqualTo("strong-password");
        assertThat(passwordEncoder.matches("strong-password", savedUser.getPasswordHash())).isTrue();
        assertThat(refreshTokenRepository.findAll()).hasSize(1);
        assertThat(refreshTokenRepository.findAll().getFirst().getTokenHash()).hasSize(64);
    }

    @Test
    void registerRejectsDuplicateEmail() throws Exception {
        userRepository.save(new User("anna@example.com", "hash", "Anna", UserRole.USER));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "ANNA@example.com",
                                  "password": "strong-password",
                                  "displayName": "Anna"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMAIL_ALREADY_EXISTS"))
                .andExpect(jsonPath("$.message").value("Email is already registered"));
    }

    @Test
    void loginReturnsTokensForValidCredentials() throws Exception {
        userRepository.save(new User(
                "anna@example.com",
                passwordEncoder.encode("strong-password"),
                "Anna",
                UserRole.USER
        ));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "Anna@example.com",
                                  "password": "strong-password"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.email").value("anna@example.com"))
                .andExpect(jsonPath("$.accessToken").isString())
                .andExpect(jsonPath("$.refreshToken").isString())
                .andExpect(jsonPath("$.user.passwordHash").doesNotExist());

        assertThat(refreshTokenRepository.findAll()).hasSize(1);
    }

    @Test
    void loginRejectsInvalidPasswordWithoutRevealingWhichFieldFailed() throws Exception {
        userRepository.save(new User(
                "anna@example.com",
                passwordEncoder.encode("strong-password"),
                "Anna",
                UserRole.USER
        ));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "anna@example.com",
                                  "password": "wrong-pass"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"))
                .andExpect(jsonPath("$.message").value("Invalid email or password."));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "missing@example.com",
                                  "password": "wrong-pass"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"))
                .andExpect(jsonPath("$.message").value("Invalid email or password."));
    }

    @Test
    void refreshRotatesTokenAndRejectsReuse() throws Exception {
        AuthTokens initialTokens = registerAndExtractTokens();

        MvcResult refreshResult = mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshRequestBody(initialTokens.refreshToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isString())
                .andExpect(jsonPath("$.refreshToken").isString())
                .andReturn();

        AuthTokens rotatedTokens = extractTokens(refreshResult);
        List<RefreshToken> tokens = refreshTokenRepository.findAll();

        assertThat(tokens).hasSize(2);
        assertThat(tokens).anyMatch(token -> token.getRevokedAt() != null);
        assertThat(rotatedTokens.refreshToken()).isNotEqualTo(initialTokens.refreshToken());
        assertThat(rotatedTokens.accessToken()).isNotBlank();

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshRequestBody(initialTokens.refreshToken())))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("REVOKED_REFRESH_TOKEN"))
                .andExpect(jsonPath("$.message").value("Invalid refresh token."));
    }

    @Test
    void refreshRejectsExpiredToken() throws Exception {
        User user = persistUser("anna@example.com");
        String rawRefreshToken = persistExpiredRefreshToken(user);

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .header(RequestIdFilter.REQUEST_ID_HEADER, "request-expired-refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshRequestBody(rawRefreshToken)))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(RequestIdFilter.REQUEST_ID_HEADER, "request-expired-refresh"))
                .andExpect(jsonPath("$.code").value("EXPIRED_REFRESH_TOKEN"))
                .andExpect(jsonPath("$.message").value("Invalid refresh token."))
                .andExpect(jsonPath("$.requestId").value("request-expired-refresh"));
    }

    @Test
    void refreshRejectsRevokedToken() throws Exception {
        User user = persistUser("anna@example.com");
        String rawRefreshToken = persistRefreshToken(
                user,
                FIXED_INSTANT.plus(7, ChronoUnit.DAYS),
                FIXED_INSTANT
        );

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshRequestBody(rawRefreshToken)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("REVOKED_REFRESH_TOKEN"))
                .andExpect(jsonPath("$.message").value("Invalid refresh token."));
    }

    @Test
    void refreshRejectsUnknownToken() throws Exception {
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshRequestBody("unknown-refresh-token")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_REFRESH_TOKEN"))
                .andExpect(jsonPath("$.message").value("Invalid refresh token."));
    }

    @Test
    void accessTokenCannotBeUsedAsRefreshToken() throws Exception {
        User user = persistUser("anna@example.com");
        String accessToken = jwtAccessTokenService.createAccessToken(user);

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshRequestBody(accessToken)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_REFRESH_TOKEN"))
                .andExpect(jsonPath("$.message").value("Invalid refresh token."));
    }

    @Test
    void usersMeReturnsCurrentUser() throws Exception {
        User user = userRepository.save(new User(
                "anna@example.com",
                passwordEncoder.encode("strong-password"),
                "Anna",
                UserRole.USER
        ));
        String accessToken = jwtAccessTokenService.createAccessToken(user);

        mockMvc.perform(get("/api/v1/users/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(user.getId().toString()))
                .andExpect(jsonPath("$.email").value("anna@example.com"))
                .andExpect(jsonPath("$.displayName").value("Anna"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void usersMeRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/v1/users/me")
                        .header(RequestIdFilter.REQUEST_ID_HEADER, "request-auth"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(RequestIdFilter.REQUEST_ID_HEADER, "request-auth"))
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"))
                .andExpect(jsonPath("$.message").value("Authentication is required"))
                .andExpect(jsonPath("$.requestId").value("request-auth"));
    }

    @Test
    void usersMeRejectsInvalidAccessToken() throws Exception {
        mockMvc.perform(get("/api/v1/users/me")
                        .header(RequestIdFilter.REQUEST_ID_HEADER, "request-token")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer invalid-token"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(RequestIdFilter.REQUEST_ID_HEADER, "request-token"))
                .andExpect(jsonPath("$.code").value("INVALID_TOKEN"))
                .andExpect(jsonPath("$.message").value("Access token is invalid"))
                .andExpect(jsonPath("$.requestId").value("request-token"));
    }

    @Test
    void refreshTokenCannotBeUsedAsAccessToken() throws Exception {
        AuthTokens tokens = registerAndExtractTokens();

        mockMvc.perform(get("/api/v1/users/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokens.refreshToken()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_TOKEN"))
                .andExpect(jsonPath("$.message").value("Access token is invalid"));
    }

    @Test
    void logoutRevokesRefreshToken() throws Exception {
        AuthTokens tokens = registerAndExtractTokens();

        mockMvc.perform(post("/api/v1/auth/logout")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokens.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshRequestBody(tokens.refreshToken())))
                .andExpect(status().isNoContent());

        assertThat(refreshTokenRepository.findAll()).hasSize(1);
        assertThat(refreshTokenRepository.findAll().getFirst().getRevokedAt()).isEqualTo(FIXED_INSTANT);

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshRequestBody(tokens.refreshToken())))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("REVOKED_REFRESH_TOKEN"));
    }

    @Test
    void logoutIsIdempotentForUnknownOrRevokedToken() throws Exception {
        AuthTokens tokens = registerAndExtractTokens();

        mockMvc.perform(post("/api/v1/auth/logout")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokens.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshRequestBody(tokens.refreshToken())))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/auth/logout")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokens.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshRequestBody(tokens.refreshToken())))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/auth/logout")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokens.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshRequestBody("unknown-refresh-token")))
                .andExpect(status().isNoContent());
    }

    @Test
    void logoutRequiresAuthentication() throws Exception {
        mockMvc.perform(post("/api/v1/auth/logout")
                        .header(RequestIdFilter.REQUEST_ID_HEADER, "request-logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshRequestBody("unknown-refresh-token")))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(RequestIdFilter.REQUEST_ID_HEADER, "request-logout"))
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"))
                .andExpect(jsonPath("$.message").value("Authentication is required"))
                .andExpect(jsonPath("$.requestId").value("request-logout"));
    }

    private AuthTokens registerAndExtractTokens() throws Exception {
        MvcResult registerResult = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "anna@example.com",
                                  "password": "strong-password",
                                  "displayName": "Anna"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        return extractTokens(registerResult);
    }

    private AuthTokens extractTokens(MvcResult result) throws Exception {
        JsonNode body = OBJECT_MAPPER.readTree(result.getResponse().getContentAsString());
        return new AuthTokens(
                body.get("accessToken").asText(),
                body.get("refreshToken").asText()
        );
    }

    private User persistUser(String email) {
        return userRepository.save(new User(
                email,
                passwordEncoder.encode("strong-password"),
                "Anna",
                UserRole.USER
        ));
    }

    private String persistRefreshToken(User user, Instant expiresAt, Instant revokedAt) {
        String rawRefreshToken = refreshTokenCryptoServiceToken();
        RefreshToken refreshToken = new RefreshToken(
                user.getId(),
                refreshTokenCryptoService.hash(rawRefreshToken),
                expiresAt
        );
        if (revokedAt != null) {
            refreshToken.revoke(revokedAt);
        }
        refreshTokenRepository.save(refreshToken);
        return rawRefreshToken;
    }

    private String persistExpiredRefreshToken(User user) {
        String rawRefreshToken = persistRefreshToken(user, FIXED_INSTANT.plus(1, ChronoUnit.MINUTES), null);
        RefreshToken persistedToken = refreshTokenRepository.findByTokenHash(
                refreshTokenCryptoService.hash(rawRefreshToken)
        ).orElseThrow();

        jdbcTemplate.update(
                "update refresh_tokens set created_at = ?, expires_at = ? where id = ?",
                java.sql.Timestamp.from(FIXED_INSTANT.minus(2, ChronoUnit.HOURS)),
                java.sql.Timestamp.from(FIXED_INSTANT.minus(1, ChronoUnit.HOURS)),
                persistedToken.getId()
        );
        return rawRefreshToken;
    }

    private String refreshTokenCryptoServiceToken() {
        return "refresh-token-" + System.nanoTime();
    }

    private String refreshRequestBody(String refreshToken) {
        return """
                {
                  "refreshToken": "%s"
                }
                """.formatted(refreshToken);
    }

    record AuthTokens(String accessToken, String refreshToken) {
    }

    @TestConfiguration
    static class FixedTimeConfig {

        @Bean("testClock")
        @Primary
        Clock testClock() {
            return Clock.fixed(FIXED_INSTANT, ZoneOffset.UTC);
        }

        @Bean
        TimeProvider timeProvider() {
            return () -> FIXED_INSTANT;
        }
    }
}
