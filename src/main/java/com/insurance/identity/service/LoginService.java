
package com.insurance.identity.service;

import com.insurance.identity.dto.LoginRequest;
import com.insurance.identity.dto.TokenResponse;
import com.insurance.identity.entity.IdentityUser;
import com.insurance.identity.repository.IdentityUserRepository;
import com.insurance.identity.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LoginService {
    private final IdentityUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public LoginService(
            IdentityUserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            RefreshTokenService refreshTokenService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    @Transactional
    public TokenResponse login(LoginRequest request) {
        IdentityUser user = userRepository
                .findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(this::invalidCredentials);

        if (!user.isActive()
                || user.getPasswordHash() == null
                || !passwordEncoder.matches(
                request.password(), user.getPasswordHash())) {
            throw invalidCredentials();
        }

        String accessToken = jwtService.createAccessToken(user);
        String refreshToken =
                refreshTokenService.createForUser(user.getId());

        return new TokenResponse(
                accessToken,
                refreshToken,
                "Bearer",
                jwtService.getExpirationSeconds()
        );
    }

    private ResponseStatusException invalidCredentials() {
        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password");
    }
}
