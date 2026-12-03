
package com.insurance.identity.repository;

import com.insurance.identity.entity.RefreshToken;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository
        extends JpaRepository<RefreshToken, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from RefreshToken t where t.tokenHash = :hash")
    Optional<RefreshToken> findByHashForUpdate(
            @Param("hash") String hash);

    @Modifying
    @Query("""
        update RefreshToken t
        set t.revokedAt = CURRENT_TIMESTAMP
        where t.tokenFamily = :family and t.revokedAt is null
        """)
    int revokeFamily(@Param("family") UUID family);

    @Modifying
    @Query("""
        update RefreshToken t
        set t.revokedAt = CURRENT_TIMESTAMP
        where t.userId = :userId and t.revokedAt is null
        """)
    int revokeAllForUser(@Param("userId") UUID userId);
}
