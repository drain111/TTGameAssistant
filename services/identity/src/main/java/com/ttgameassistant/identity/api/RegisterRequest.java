package com.ttgameassistant.identity.api;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request record for POST /api/auth/register. Validated with Jakarta Bean Validation
 * annotations — the same constraints are documented in contracts/openapi/identity.yaml.
 */
public record RegisterRequest(
        @Schema(required = true, format = "email", maxLength = 254, example = "user@example.com") @NotBlank @Email @Size(max = 254) String email,
        @Schema(required = true, format = "password", minLength = 8, maxLength = 128, example = "SecurePassword123!") @NotBlank @Size(min = 8, max = 128) String password,
        @Schema(required = true, maxLength = 64, example = "User Name") @NotBlank @Size(max = 64) String displayName
) {
}