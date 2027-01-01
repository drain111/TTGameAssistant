package com.ttgameassistant.identity.api;

import com.ttgameassistant.identity.domain.User;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

/**
 * Response record for successful register and login. Never includes the password
 * or password hash — the client only sees public identity data.
 */
public record UserResponse(
        @Schema(required = true, format = "uuid", example = "550e8400-e29b-41d4-a716-446655440000") UUID id,
        @Schema(required = true, format = "email", example = "user@example.com") String email,
        @Schema(required = true, example = "User Name") String displayName,
        @Schema(required = true, example = "false") boolean emailVerified,
        @Schema(required = true, format = "date-time", example = "2027-01-01T09:00:00Z") Instant createdAt
) {

    public static UserResponse fromDomain(User user) {
        return new UserResponse(
                user.id(),
                user.email(),
                user.displayName(),
                user.emailVerified(),
                user.createdAt()
        );
    }
}