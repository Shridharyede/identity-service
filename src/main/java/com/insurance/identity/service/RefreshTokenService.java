
package com.insurance.identity.service;

import com.insurance.identity.dto.TokenResponse;
import com.insurance.identity.entity.IdentityUser;
import com.insurance.identity.entity.RefreshToken;
import com.insurance.identity.repository.IdentityUserRepository;
import com.insurance.identity.repository.RefreshTokenRepository;
import com.insurance.identity.security.JwtService;
import com.insurance.identity.security.TokenUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.UUID;

@Service
public class RefreshTokenService {
    private final RefreshTokenRepository tokenRepository;
    private final IdentityUserRepository userRepository;
    private final JwtService jwtService;
    private final long refreshDays;

    public RefreshTokenService(
            RefreshTokenRepository tokenRepository,
            IdentityUserRepository userRepository,
            JwtService jwtService,
            @Value("${app.refresh-token-days:14}") long refreshDays
    ) {
        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.refreshDays = refreshDays;
    }

    @Transactional
    public String createForUser(UUID userId) {
        String raw = TokenUtils.generateOpaqueToken();

        tokenRepository.save(new RefreshToken(
                userId,
                TokenUtils.sha256(raw),
                UUID.randomUUID(),
                Instant.now().plusSeconds(refreshDays * 86400)
        ));

        return raw;
    }

    @Transactional(noRollbackFor = ResponseStatusException.class)
    public TokenResponse refresh(String rawToken) {
        String hash = TokenUtils.sha256(rawToken);

        RefreshToken old = tokenRepository.findByHashForUpdate(hash)
                .orElseThrow(this::invalidRefreshToken);

        Instant now = Instant.now();

        if (old.getRevokedAt() != null) {
            tokenRepository.revokeFamily(old.getTokenFamily());
            throw invalidRefreshToken();
        }

        if (!old.getExpiresAt().isAfter(now)) {
            tokenRepository.revokeFamily(old.getTokenFamily());
            throw invalidRefreshToken();
        }

        IdentityUser user = userRepository.findById(old.getUserId())
                .filter(IdentityUser::isActive)
                .orElseThrow(this::invalidRefreshToken);

        String replacementRaw = TokenUtils.generateOpaqueToken();

        RefreshToken replacement = new RefreshToken(
                user.getId(),
                TokenUtils.sha256(replacementRaw),
                old.getTokenFamily(),
                now.plusSeconds(refreshDays * 86400)
        );

        tokenRepository.saveAndFlush(replacement);
        old.revoke(now, replacement.getId());

        return new TokenResponse(
                jwtService.createAccessToken(user),
                replacementRaw,
                "Bearer",
                jwtService.getExpirationSeconds()
        );
    }

    @Transactional(noRollbackFor = ResponseStatusException.class)
    public void revokeForUser(UUID userId, String rawToken) {
        RefreshToken token = tokenRepository
                .findByHashForUpdate(TokenUtils.sha256(rawToken))
                .orElse(null);

        // Logout is idempotent for unknown or already-revoked tokens.
        if (token == null || token.getRevokedAt() != null) {
            return;
        }

        if (!token.getUserId().equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Token does not belong to this user");
        }

        tokenRepository.revokeFamily(token.getTokenFamily());
    }

    private ResponseStatusException invalidRefreshToken() {
        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Refresh token is invalid, expired, or revoked");
    }
}
