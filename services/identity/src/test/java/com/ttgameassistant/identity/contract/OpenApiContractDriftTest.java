package com.ttgameassistant.identity.contract;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Spec-drift test (hard rule 6, P0-3 template): boots the full context,
 * fetches the live OpenAPI spec from /v3/api-docs, and diffs it against
 * contracts/openapi/identity.yaml. Any difference fails the build.
 *
 * The contract file is the source of truth: fix the code, never the contract.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "spring.main.banner-mode=off")
class OpenApiContractDriftTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("live /v3/api-docs matches contracts/openapi/identity.yaml")
    void liveSpecMatchesContract() throws Exception {
        String liveJson = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode live = MAPPER.readTree(liveJson);

        Path contractPath = locateContractFile();
        assertThat(contractPath).as("contracts/openapi/identity.yaml exists").isNotNull();

        JsonNode contract = MAPPER.readTree(Files.newInputStream(contractPath));

        // Normalize both specs through the same mapper and compare the parts
        // that must match: paths, operations, parameters, request/response
        // schemas. Top-level metadata (info.title/version/description,
        // servers) is intentionally excluded — springdoc injects its own.
        assertThat(live.path("paths"))
                .as("paths differ from the contract — update the CODE to match the contract, not the other way around")
                .isEqualTo(contract.path("paths"));

        assertThat(live.path("components").path("schemas"))
                .as("component schemas differ from the contract")
                .isEqualTo(contract.path("components").path("schemas"));
    }

    private Path locateContractFile() {
        // Walk up from the test's working directory (services/identity) to the
        // repo root, then resolve the contract path.
        Path dir = Path.of("").toAbsolutePath();
        for (int i = 0; i < 6 && dir != null; i++) {
            Path candidate = dir.resolve("contracts/openapi/identity.yaml");
            if (Files.exists(candidate)) {
                return candidate;
            }
            dir = dir.getParent();
        }
        return null;
    }
}
