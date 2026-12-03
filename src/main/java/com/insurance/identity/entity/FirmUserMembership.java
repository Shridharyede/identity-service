
package com.insurance.identity.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "firm_user_memberships")
public class FirmUserMembership {
    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "firm_id", nullable = false)
    private UUID firmId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private FirmRole role;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected FirmUserMembership() {}

    public FirmUserMembership(UUID userId, UUID firmId, FirmRole role) {
        this.id = UUID.randomUUID();
        this.userId = userId;
        this.firmId = firmId;
        this.role = role;
    }

    @PrePersist
    void prePersist() {
        createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public UUID getFirmId() { return firmId; }
    public FirmRole getRole() { return role; }
    public Instant getCreatedAt() { return createdAt; }

    public enum FirmRole {
        FIRM_ADMIN, FIRM_USER
    }
}
