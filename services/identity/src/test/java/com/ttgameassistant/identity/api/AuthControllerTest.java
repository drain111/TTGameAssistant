package com.ttgameassistant.identity.api;

import com.ttgameassistant.identity.domain.EmailAlreadyRegisteredException;
import com.ttgameassistant.identity.domain.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Contract test for auth endpoints. Validates the request/response shapes,
 * validation errors, and error responses against the OpenAPI contract.
 */
@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private com.ttgameassistant.identity.domain.AuthService authService;

    @Test
    void register_returns201_withUserResponse() throws Exception {
        UUID id = UUID.randomUUID();
        User user = new User(id, "test@example.com", "Test User", "hashed", false, Instant.now());
        org.mockito.Mockito.when(authService.register("test@example.com", "password123", "Test User"))
                .thenReturn(user);

        String body = """
                {"email": "test@example.com", "password": "password123", "displayName": "Test User"}
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.displayName").value("Test User"))
                .andExpect(jsonPath("$.emailVerified").value(false));
    }

    @Test
    void register_returns400_onValidationError() throws Exception {
        String body = """
                {"email": "invalid", "password": "short", "displayName": ""}
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("validation_failed"))
                .andExpect(jsonPath("$.violations").isArray());
    }

    @Test
    void register_returns409_onDuplicateEmail() throws Exception {
        org.mockito.Mockito.when(authService.register("duplicate@example.com", "password123", "Test"))
                .thenThrow(new EmailAlreadyRegisteredException("duplicate@example.com"));

        String body = """
                {"email": "duplicate@example.com", "password": "password123", "displayName": "Test"}
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("email_already_registered"));
    }

    @Test
    void login_returns200_onValidCredentials() throws Exception {
        UUID id = UUID.randomUUID();
        User user = new User(id, "test@example.com", "Test User", "hashed", false, Instant.now());
        org.mockito.Mockito.when(authService.login("test@example.com", "password123"))
                .thenReturn(Optional.of(user));

        String body = """
                {"email": "test@example.com", "password": "password123"}
                """;

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.email").value("test@example.com"));
    }

    @Test
    void login_returns401_onInvalidCredentials() throws Exception {
        org.mockito.Mockito.when(authService.login("unknown@example.com", "wrong"))
                .thenReturn(Optional.empty());

        String body = """
                {"email": "unknown@example.com", "password": "wrong"}
                """;

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("invalid_credentials"));
    }
}