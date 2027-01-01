package com.ttgameassistant.identity.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.Optional;

/**
 * Authentication endpoints: register and login. Transport adapter — stays thin:
 * parse/validate → delegate to AuthService → return response.
 *
 * <p>No business logic here. All password hashing, user lookup, and validation
 * happens in the application/domain layers.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final com.ttgameassistant.identity.domain.AuthService authService;

    public AuthController(com.ttgameassistant.identity.domain.AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a new user account", operationId = "register")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User created",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiExceptionHandler.ValidationError.class))),
            @ApiResponse(responseCode = "409", description = "Email already registered",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)))
    })
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        var user = authService.register(request.email(), request.password(), request.displayName());
        return UserResponse.fromDomain(user);
    }

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Authenticate with email and password", operationId = "login")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Authentication successful",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "401", description = "Invalid credentials (uniform response - does not reveal whether email exists)",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)))
    })
    public UserResponse login(@Valid @RequestBody LoginRequest request) {
        Optional<com.ttgameassistant.identity.domain.User> userOpt = authService.login(request.email(), request.password());
        return userOpt.map(UserResponse::fromDomain)
                .orElseThrow(() -> new InvalidCredentialsException());
    }
}