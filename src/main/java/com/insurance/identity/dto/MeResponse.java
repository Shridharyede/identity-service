
package com.insurance.identity.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record MeResponse(
        UUID userId,
        String email,
        String fullName,
        String platformRole,
        List<Membership> memberships
) {
    public record Membership(UUID firmId, String role, Instant createdAt) {}
}
