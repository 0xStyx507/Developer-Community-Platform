package com.community.platform.infrastructure.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.community.platform.infrastructure.config.SecurityProperties;
import com.community.platform.domain.model.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Date;
import java.util.Optional;

@Service
@RequiredArgsConstructor
/** Creates and validates JWT access tokens using the configured issuer and secret. */
public class TokenService {

    private final SecurityProperties properties;

    /** Includes only claims required by authorization and identity lookup. */
    public String createAccessToken(User user) {
        Instant now = Instant.now();
        return JWT.create()
                .withIssuer(properties.issuer())
                .withSubject(user.getEmail())
                .withClaim("uid", user.getId())
                .withClaim("role", user.getRole().name())
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(now.plusSeconds(properties.accessTokenTtlSeconds())))
                .sign(algorithm());
    }

    /** Returns an empty result for invalid, expired, or incorrectly signed tokens. */
    public Optional<DecodedJWT> verify(String token) {
        try {
            return Optional.of(JWT.require(algorithm())
                    .withIssuer(properties.issuer())
                    .build()
                    .verify(token));
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }

    /** Builds the HMAC algorithm from externalized configuration; the secret is never logged. */
    private Algorithm algorithm() {
        return Algorithm.HMAC256(properties.secret());
    }
}
