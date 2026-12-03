
package com.insurance.identity.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "identity_users")
public class IdentityUser {
    @Id
    private UUID id;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(name = "password_hash")
    private String passwordHash;

    @Column(name = "full_name", nullable = false, length = 200)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private UserStatus status = UserStatus.PENDING_ACTIVATION;

    @Column(name = "platform_role", nullable = false, length = 30)
    private String platformRole = "USER";

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected IdentityUser() {}

    public IdentityUser(String email, String fullName) {
        this.id = UUID.randomUUID();
        this.email = email;
        this.fullName = fullName;
        this.status = UserStatus.PENDING_ACTIVATION;
        this.platformRole = "USER";
    }

    public void activate(String passwordHash) {
        if (status != UserStatus.PENDING_ACTIVATION) {
            throw new IllegalStateException("User cannot be activated");
        }
        this.passwordHash = passwordHash;
        this.status = UserStatus.ACTIVE;
    }

    public boolean isActive() {
        return status == UserStatus.ACTIVE;
    }

    @PrePersist
    void prePersist() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getFullName() { return fullName; }
    public UserStatus getStatus() { return status; }
    public String getPlatformRole() { return platformRole; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public enum UserStatus {
        PENDING_ACTIVATION, ACTIVE, LOCKED
    }
}
