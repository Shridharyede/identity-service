package com.insurance.identity.dto;

import com.insurance.identity.entity.FirmUserMembership;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import com.insurance.identity.entity.FirmUserMembership.FirmRole;

import java.util.UUID;

public record InvitationRequest(

        @NotNull
        UUID firmId,

        @NotBlank
        @Email
        String email,

        @NotBlank
        @Size(max = 200)
        String fullName,

        @NotNull
        FirmUserMembership.FirmRole role

) {
}