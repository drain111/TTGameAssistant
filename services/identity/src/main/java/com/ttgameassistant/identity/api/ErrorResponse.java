package com.ttgameassistant.identity.api;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Generic error response shape for auth failures (401, 409). Contract-first:
 * this shape is documented in contracts/openapi/identity.yaml as ErrorResponse.
 */
public record ErrorResponse(
        @Schema(example = "invalid_credentials", required = true) String code,
        @Schema(example = "Invalid email or password", required = true) String message
) {
}