
package com.insurance.identity.repository;

import com.insurance.identity.entity.FirmUserMembership;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FirmUserMembershipRepository
        extends JpaRepository<FirmUserMembership, UUID> {

    List<FirmUserMembership> findByUserId(UUID userId);

    Optional<FirmUserMembership> findByUserIdAndFirmId(
            UUID userId, UUID firmId);

    boolean existsByUserIdAndFirmIdAndRole(
            UUID userId, UUID firmId,
            FirmUserMembership.FirmRole role);
}
