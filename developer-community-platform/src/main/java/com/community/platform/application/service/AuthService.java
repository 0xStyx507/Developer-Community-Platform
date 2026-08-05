package com.community.platform.application.service;

import com.community.platform.adapters.out.persistence.auth.RefreshTokenJpaRepository;
import com.community.platform.adapters.out.persistence.user.UserJpaRepository;
import com.community.platform.adapters.in.web.error.ConflictException;
import com.community.platform.adapters.in.web.error.UnauthorizedException;
import com.community.platform.application.dto.auth.LoginRequest;
import com.community.platform.application.dto.auth.RegisterRequest;
import com.community.platform.domain.model.auth.RefreshToken;
import com.community.platform.domain.model.user.User;
import com.community.platform.domain.model.user.UserRole;
import com.community.platform.infrastructure.config.SecurityProperties;
import com.community.platform.infrastructure.security.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
/** Coordinates registration, credential authentication, and refresh-token rotation. */
public class AuthService {

    private final UserJpaRepository userRepository;
    private final RefreshTokenJpaRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;
    private final SecurityProperties securityProperties;
    private final AuditService auditService;
    private final SecureRandom secureRandom = new SecureRandom();

    @Transactional
    /** Creates a USER account and immediately establishes its first session. */
    public Session register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("An account with this email already exists");
        }
        User user = userRepository.save(new User(email, passwordEncoder.encode(request.password()), UserRole.USER));
        auditService.record(user, "USER_REGISTERED", "USER", user.getId().toString(), null);
        return issueSession(user);
    }

    @Transactional
    /** Delegates password verification to Spring Security before issuing tokens. */
    public Session login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().trim().toLowerCase(), request.password()));
        User user = (User) authentication.getPrincipal();
        auditService.record(user, "USER_LOGIN", "USER", user.getId().toString(), null);
        return issueSession(user);
    }

    @Transactional
    /** Rotates a valid refresh token so a stolen token cannot be reused indefinitely. */
    public Session refresh(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new UnauthorizedException("Refresh token is required");
        }
        RefreshToken storedToken = refreshTokenRepository.findByTokenHash(hash(rawRefreshToken))
                .filter(RefreshToken::isUsable)
                .orElseThrow(() -> new UnauthorizedException("Refresh token is invalid or expired"));
        storedToken.revoke();
        return issueSession(storedToken.getUser());
    }

    @Transactional
    /** Revokes the current refresh token without exposing whether a token exists. */
    public void logout(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            return;
        }
        refreshTokenRepository.findByTokenHash(hash(rawRefreshToken)).ifPresent(token -> {
            token.revoke();
            auditService.record(token.getUser(), "USER_LOGOUT", "USER", token.getUser().getId().toString(), null);
        });
    }

    /** Generates a short-lived access token and stores only a hash of the refresh token. */
    private Session issueSession(User user) {
        byte[] bytes = new byte[48];
        secureRandom.nextBytes(bytes);
        String refreshToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        refreshTokenRepository.save(new RefreshToken(
                hash(refreshToken),
                user,
                OffsetDateTime.now().plusSeconds(securityProperties.refreshTokenTtlSeconds())));
        return new Session(tokenService.createAccessToken(user), refreshToken, user);
    }

    /** Hashes refresh tokens before persistence, preventing raw token recovery from the database. */
    private String hash(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }

    public record Session(String accessToken, String refreshToken, User user) {
    }
}
