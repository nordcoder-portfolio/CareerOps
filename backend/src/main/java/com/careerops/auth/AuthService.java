package com.careerops.auth;

import com.careerops.common.error.ConflictException;
import com.careerops.common.time.TimeProvider;
import com.careerops.user.User;
import com.careerops.user.UserRepository;
import com.careerops.user.UserRole;
import java.time.Instant;
import jakarta.transaction.Transactional;
import java.util.UUID;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtAccessTokenService jwtAccessTokenService;
    private final RefreshTokenCryptoService refreshTokenCryptoService;
    private final TimeProvider timeProvider;

    public AuthService(
            UserRepository userRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtAccessTokenService jwtAccessTokenService,
            RefreshTokenCryptoService refreshTokenCryptoService,
            TimeProvider timeProvider
    ) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtAccessTokenService = jwtAccessTokenService;
        this.refreshTokenCryptoService = refreshTokenCryptoService;
        this.timeProvider = timeProvider;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("EMAIL_ALREADY_EXISTS", "Email is already registered");
        }

        User user = userRepository.save(new User(
                email,
                passwordEncoder.encode(request.password()),
                request.displayName().trim(),
                UserRole.USER
        ));

        TokenPairResponse tokens = issueTokenPair(user);
        return new AuthResponse(UserResponse.from(user), tokens.accessToken(), tokens.refreshToken());
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        User user = userRepository.findByEmailIgnoreCase(email)
                .filter(foundUser -> passwordEncoder.matches(request.password(), foundUser.getPasswordHash()))
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password."));

        TokenPairResponse tokens = issueTokenPair(user);
        return new AuthResponse(UserResponse.from(user), tokens.accessToken(), tokens.refreshToken());
    }

    @Transactional
    public TokenPairResponse refresh(RefreshTokenRequest request) {
        String hashedToken = refreshTokenCryptoService.hash(request.refreshToken());
        RefreshToken persistedToken = refreshTokenRepository.findByTokenHash(hashedToken)
                .orElseThrow(() -> new RefreshTokenFailureException("INVALID_REFRESH_TOKEN"));

        if (persistedToken.getRevokedAt() != null) {
            throw new RefreshTokenFailureException("REVOKED_REFRESH_TOKEN");
        }

        if (isExpired(persistedToken)) {
            throw new RefreshTokenFailureException("EXPIRED_REFRESH_TOKEN");
        }

        User user = userRepository.findById(persistedToken.getOwnerId())
                .orElseThrow(() -> new IllegalStateException("Refresh token owner is missing"));

        persistedToken.revoke(timeProvider.now());
        return issueTokenPair(user);
    }

    @Transactional
    public void logout(UUID currentUserId, LogoutRequest request) {
        String hashedToken = refreshTokenCryptoService.hash(request.refreshToken());
        refreshTokenRepository.findByOwnerIdAndTokenHash(currentUserId, hashedToken)
                .filter(token -> token.getRevokedAt() == null)
                .ifPresent(token -> token.revoke(timeProvider.now()));
    }

    private TokenPairResponse issueTokenPair(User user) {
        String accessToken = jwtAccessTokenService.createAccessToken(user);
        String refreshToken = refreshTokenCryptoService.generateToken();

        refreshTokenRepository.save(new RefreshToken(
                user.getId(),
                refreshTokenCryptoService.hash(refreshToken),
                refreshTokenCryptoService.calculateExpiry()
        ));

        return new TokenPairResponse(accessToken, refreshToken);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private boolean isExpired(RefreshToken refreshToken) {
        Instant now = timeProvider.now();
        return !refreshToken.getExpiresAt().isAfter(now);
    }
}
