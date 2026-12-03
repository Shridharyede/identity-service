
package com.insurance.identity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ActivationRequest(
        @NotBlank String token,
        @NotBlank @Size(min = 12, max = 72) String password
) {}
