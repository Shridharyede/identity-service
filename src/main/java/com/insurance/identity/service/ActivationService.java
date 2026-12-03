
package com.insurance.identity.service;

import com.insurance.identity.entity.ActivationToken;
import com.insurance.identity.entity.IdentityUser;
import com.insurance.identity.repository.ActivationTokenRepository;
import com.insurance.identity.repository.IdentityUserRepository;
import com.insurance.identity.security.TokenUtils;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;

@Service
public class ActivationService {
    private final ActivationTokenRepository tokenRepository;
    private final IdentityUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public ActivationService(
            ActivationTokenRepository tokenRepository,
            IdentityUserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void activate(String rawToken, String password) {
        String hash = TokenUtils.sha256(rawToken);

        ActivationToken token = tokenRepository.findByHashForUpdate(hash)
                .orElseThrow(() -> invalidToken());

        Instant now = Instant.now();
        if (!token.isUsable(now)) {
            throw invalidToken();
        }

        IdentityUser user = userRepository.findByIdForUpdate(token.getUserId())
                .orElseThrow(() -> invalidToken());

        if (user.getStatus()
                != IdentityUser.UserStatus.PENDING_ACTIVATION) {
            throw invalidToken();
        }

        token.consume(now);
        user.activate(passwordEncoder.encode(password));
    }

    private ResponseStatusException invalidToken() {
        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Activation token is invalid, expired, or already used");
    }
}
