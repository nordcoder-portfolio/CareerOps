package com.careerops.auth;

import com.careerops.common.time.TimeProvider;
import com.careerops.user.User;
import com.careerops.user.UserRole;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class JwtAccessTokenService {

    private static final String TOKEN_TYPE = "access";

    private final JwtEncoder jwtEncoder;
    private final JwtDecoder jwtDecoder;
    private final JwtProperties jwtProperties;
    private final TimeProvider timeProvider;

    public JwtAccessTokenService(
            JwtEncoder jwtEncoder,
            JwtDecoder jwtDecoder,
            JwtProperties jwtProperties,
            TimeProvider timeProvider
    ) {
        this.jwtEncoder = jwtEncoder;
        this.jwtDecoder = jwtDecoder;
        this.jwtProperties = jwtProperties;
        this.timeProvider = timeProvider;
    }

    public String createAccessToken(User user) {
        Instant issuedAt = timeProvider.now();
        Instant expiresAt = issuedAt.plus(jwtProperties.getAccessTtlMinutes(), ChronoUnit.MINUTES);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(user.getId().toString())
                .claim("email", user.getEmail())
                .claim("role", user.getRole().name())
                .claim("type", TOKEN_TYPE)
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .build();

        JwsHeader jwsHeader = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(jwsHeader, claims)).getTokenValue();
    }

    public AccessTokenClaims parse(String token) {
        Jwt jwt = jwtDecoder.decode(token);

        return new AccessTokenClaims(
                UUID.fromString(jwt.getSubject()),
                jwt.getClaimAsString("email"),
                UserRole.valueOf(jwt.getClaimAsString("role")),
                jwt.getIssuedAt(),
                jwt.getExpiresAt()
        );
    }
}
