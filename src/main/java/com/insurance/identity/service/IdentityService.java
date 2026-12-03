
package com.insurance.identity.service;

import com.insurance.identity.dto.MeResponse;
import com.insurance.identity.entity.IdentityUser;
import com.insurance.identity.repository.FirmUserMembershipRepository;
import com.insurance.identity.repository.IdentityUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class IdentityService {
    private final IdentityUserRepository userRepository;
    private final FirmUserMembershipRepository membershipRepository;

    public IdentityService(
            IdentityUserRepository userRepository,
            FirmUserMembershipRepository membershipRepository
    ) {
        this.userRepository = userRepository;
        this.membershipRepository = membershipRepository;
    }

    @Transactional(readOnly = true)
    public MeResponse getMe(UUID userId) {
        IdentityUser user = userRepository.findById(userId)
                .filter(IdentityUser::isActive)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Active account required"));

        var memberships = membershipRepository.findByUserId(userId)
                .stream()
                .map(m -> new MeResponse.Membership(
                        m.getFirmId(),
                        m.getRole().name(),
                        m.getCreatedAt()
                ))
                .toList();

        return new MeResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getPlatformRole(),
                memberships
        );
    }
}
