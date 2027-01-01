package com.ttgameassistant.identity.api;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Request record for POST /api/auth/login. Validated with Jakarta Bean Validation
 * annotations — the same constraints are documented in contracts/openapi/identity.yaml.
 */
public record LoginRequest(
        @Schema(required = true, format = "email", maxLength = 254, example = "user@example.com") @NotBlank @Email String email,
        @Schema(required = true, format = "password", example = "SecurePassword123!") @NotBlank String password
) {
}