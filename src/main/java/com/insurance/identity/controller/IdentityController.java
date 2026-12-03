
package com.insurance.identity.controller;

import com.insurance.identity.dto.*;
import com.insurance.identity.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/identity")
public class IdentityController {
    private final InvitationService invitationService;
    private final ActivationService activationService;
    private final LoginService loginService;
    private final RefreshTokenService refreshTokenService;
    private final IdentityService identityService;

    public IdentityController(
            InvitationService invitationService,
            ActivationService activationService,
            LoginService loginService,
            RefreshTokenService refreshTokenService,
            IdentityService identityService
    ) {
        this.invitationService = invitationService;
        this.activationService = activationService;
        this.loginService = loginService;
        this.refreshTokenService = refreshTokenService;
        this.identityService = identityService;
    }

    @PostMapping("/invitations")
    public ResponseEntity<InvitationResponse> invite(
            @Valid @RequestBody InvitationRequest request,
            Authentication authentication
    ) {
        UUID actorId = UUID.fromString(authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(invitationService.invite(actorId, request));
    }

    @PostMapping("/activate")
    public ResponseEntity<Void> activate(
            @Valid @RequestBody ActivationRequest request
    ) {
        activationService.activate(request.token(), request.password());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/login")
    public TokenResponse login(
            @Valid @RequestBody LoginRequest request
    ) {
        return loginService.login(request);
    }

    @PostMapping("/refresh")
    public TokenResponse refresh(
            @Valid @RequestBody RefreshRequest request
    ) {
        return refreshTokenService.refresh(request.refreshToken());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @Valid @RequestBody LogoutRequest request,
            Authentication authentication
    )
    {
        UUID userId = UUID.fromString(authentication.getName());
        refreshTokenService.revokeForUser(userId, request.refreshToken());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public MeResponse me(Authentication authentication) {

        UUID userId = UUID.fromString(authentication.getName());
        return identityService.getMe(userId);
    }
}
