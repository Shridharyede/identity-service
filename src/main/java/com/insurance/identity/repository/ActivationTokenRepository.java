
package com.insurance.identity.repository;

import com.insurance.identity.entity.ActivationToken;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ActivationTokenRepository
        extends JpaRepository<ActivationToken, java.util.UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from ActivationToken t where t.tokenHash = :hash")
    Optional<ActivationToken> findByHashForUpdate(
            @Param("hash") String hash);
}
