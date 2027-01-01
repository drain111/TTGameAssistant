package com.ttgameassistant.identity;

import com.ttgameassistant.identity.domain.User;
import com.ttgameassistant.identity.domain.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Full-context smoke test: boots the whole application against a real postgres
 * (Testcontainers) and proves the Flyway V0/V1 migrations apply cleanly on
 * startup and the write path works end to end. This is the Testcontainers-on-
 * Podman check the execution plan flagged as a risk.
 *
 * <p>Hard rule 2: tests are written, not run — the human runs them.
 */
@Testcontainers
@SpringBootTest
class IdentityApplicationMigrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(
            DockerImageName.parse("docker.io/library/postgres:18").asCompatibleSubstituteFor("postgres"))
            .withDatabaseName("ttga")
            .withUsername("ttga")
            .withPassword("test");

    @DynamicPropertySource
    static void datasourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.flyway.url", postgres::getJdbcUrl);
        registry.add("spring.flyway.user", postgres::getUsername);
        registry.add("spring.flyway.password", postgres::getPassword);
    }

    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("application context starts, Flyway migrations applied, repository usable")
    void contextStartsAndMigrationsApplied() {
        User saved = userRepository.save(User.unverified(
                java.util.UUID.randomUUID(), "smoke@example.com", "Smoke", null, java.time.Instant.now()));

        assertThat(saved.emailVerified()).isFalse();
        assertThat(userRepository.findByEmail("smoke@example.com")).isPresent();
    }
}