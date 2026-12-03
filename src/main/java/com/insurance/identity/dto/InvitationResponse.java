
package com.insurance.identity.dto;

import java.time.Instant;
import java.util.UUID;

public record InvitationResponse(
        UUID userId,
        UUID firmId,
        String email,
        String status,
        Instant invitationExpiresAt
) {}
