package com.ttgameassistant.identity.infrastructure;

import com.ttgameassistant.identity.domain.User;
import com.ttgameassistant.identity.domain.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import javax.sql.DataSource;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Repository test against a real postgres (Testcontainers 2.x + Podman's
 * Docker-compatible API — socket recorded in docs/versions.md, P0-2).
 * Flyway runs the real V0/V1 migrations, so the test proves the migration
 * applies cleanly, not just that JPA can map.
 *
 * <p>Hard rule 2: tests are written, not run — the human runs them.
 */
@Testcontainers
@DataJpaTest(showSql = false)
@Import({JpaUserRepository.class, FlywayTestConfig.class})
class JpaUserRepositoryTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(
            DockerImageName.parse("docker.io/library/postgres:18").asCompatibleSubstituteFor("postgres"))
            .withDatabaseName("identity")
            .withUsername("ttga")
            .withPassword("test")
            .withStartupTimeout(java.time.Duration.ofSeconds(120));

    @DynamicPropertySource
    static void datasourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DataSource dataSource;

    @Test
    @DisplayName("save persists a user and findByEmail finds it")
    void saveAndFindByEmail() {
        UUID id = UUID.randomUUID();
        User saved = userRepository.save(User.unverified(id, "user@example.com", "User", "hash", Instant.now()));

        assertThat(saved.id()).isEqualTo(id);
        assertThat(saved.emailVerified()).isFalse();

        Optional<User> found = userRepository.findByEmail("user@example.com");
        assertThat(found).isPresent();
        assertThat(found.get().displayName()).isEqualTo("User");
        assertThat(found.get().passwordHash()).isEqualTo("hash");
    }

    @Test
    @DisplayName("existsByEmail reflects saved users")
    void existsByEmail() {
        assertThat(userRepository.existsByEmail("nobody@example.com")).isFalse();

        userRepository.save(User.unverified(UUID.randomUUID(), "someone@example.com", "Someone", null, Instant.now()));

        assertThat(userRepository.existsByEmail("someone@example.com")).isTrue();
    }

    @Test
    @DisplayName("the unique email constraint rejects a duplicate")
    void duplicateEmailRejected() {
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        jdbc.update("INSERT INTO users (id, email, display_name, password_hash, email_verified, created_at) "
                        + "VALUES (?, ?, ?, ?, ?, ?)",
                UUID.randomUUID(), "dupe@example.com", "One", null, false, java.time.OffsetDateTime.now(java.time.ZoneOffset.UTC));

        assertThatThrownBy(() -> jdbc.update("INSERT INTO users (id, email, display_name, password_hash, email_verified, created_at) "
                        + "VALUES (?, ?, ?, ?, ?, ?)",
                UUID.randomUUID(), "dupe@example.com", "Two", null, false, java.time.OffsetDateTime.now(java.time.ZoneOffset.UTC)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}