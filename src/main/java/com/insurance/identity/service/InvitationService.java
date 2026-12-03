
package com.insurance.identity.service;

import com.insurance.identity.dto.InvitationRequest;
import com.insurance.identity.dto.InvitationResponse;
import com.insurance.identity.entity.ActivationToken;
import com.insurance.identity.entity.FirmUserMembership;
import com.insurance.identity.entity.IdentityUser;
import com.insurance.identity.repository.ActivationTokenRepository;
import com.insurance.identity.repository.FirmUserMembershipRepository;
import com.insurance.identity.repository.IdentityUserRepository;
import com.insurance.identity.security.TokenUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Service
public class InvitationService {
    private final IdentityUserRepository userRepository;
    private final FirmUserMembershipRepository membershipRepository;
    private final ActivationTokenRepository activationRepository;
    private final FirmRegistrationClient firmClient;
    private final EmailSender emailSender;
    private final String activationUrl;
    private final long tokenMinutes;

    public InvitationService(
            IdentityUserRepository userRepository,
            FirmUserMembershipRepository membershipRepository,
            ActivationTokenRepository activationRepository,
            FirmRegistrationClient firmClient,
            EmailSender emailSender,
            @Value("${app.frontend-activation-url}") String activationUrl,
            @Value("${app.activation-token-minutes:30}") long tokenMinutes
    ) {
        this.userRepository = userRepository;
        this.membershipRepository = membershipRepository;
        this.activationRepository = activationRepository;
        this.firmClient = firmClient;
        this.emailSender = emailSender;
        this.activationUrl = activationUrl;
        this.tokenMinutes = tokenMinutes;
    }

    @Transactional
    public InvitationResponse invite(UUID actorId, InvitationRequest request) {
        IdentityUser actor = userRepository.findById(actorId)
                .filter(IdentityUser::isActive)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Active account required"));

        boolean isPlatformAdmin =
                "PLATFORM_ADMIN".equals(actor.getPlatformRole());
        boolean isBroker = "BROKER".equals(actor.getPlatformRole());

        boolean canInviteAdmin =
                isPlatformAdmin || isBroker;
        boolean canInviteUser =
                isPlatformAdmin
                        || isBroker
                        || membershipRepository.existsByUserIdAndFirmIdAndRole(
                        actorId,
                        request.firmId(),
                        FirmUserMembership.FirmRole.FIRM_ADMIN
                );

        if (request.role() == FirmUserMembership.FirmRole.FIRM_ADMIN
                && !canInviteAdmin) {
            throw new AccessDeniedException(
                    "Only an authorized broker can invite a firm administrator");
        }

        if (request.role() == FirmUserMembership.FirmRole.FIRM_USER
                && !canInviteUser) {
            throw new AccessDeniedException(
                    "Firm administrator permission required");
        }

        final boolean approved;
        try {
            approved = firmClient.isApproved(request.firmId());
        } catch (Exception ex) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Firm Registration Service is unavailable");
        }

        if (!approved) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Firm is not approved");
        }

        String email = request.email().trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An account with this email already exists");
        }

        IdentityUser user = userRepository.saveAndFlush(
                new IdentityUser(email, request.fullName().trim()));

        FirmUserMembership.FirmRole role =
                FirmUserMembership.FirmRole.valueOf(
                        request.role().name());

        membershipRepository.save(
                new FirmUserMembership(user.getId(), request.firmId(), role));

        String rawToken = TokenUtils.generateOpaqueToken();
        Instant expiresAt = Instant.now().plusSeconds(tokenMinutes * 60);

        activationRepository.save(new ActivationToken(
                user.getId(),
                request.firmId(),
                TokenUtils.sha256(rawToken),
                expiresAt
        ));

        String separator = activationUrl.contains("?") ? "&" : "?";
        String link = activationUrl + separator + "token=" + rawToken;

        emailSender.sendActivationLink(email, link);

        return new InvitationResponse(
                user.getId(),
                request.firmId(),
                email,
                user.getStatus().name(),
                expiresAt
        );
    }
}
