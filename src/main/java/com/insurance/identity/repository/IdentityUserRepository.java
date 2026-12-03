
package com.insurance.identity.repository;

import com.insurance.identity.entity.IdentityUser;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface IdentityUserRepository
        extends JpaRepository<IdentityUser, UUID> {

    Optional<IdentityUser> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from IdentityUser u where u.id = :id")
    Optional<IdentityUser> findByIdForUpdate(@Param("id") UUID id);
}
