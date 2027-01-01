package com.ttgameassistant.identity.infrastructure;

import com.ttgameassistant.identity.domain.User;
import com.ttgameassistant.identity.domain.UserQueryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Read-path test for the hand-written SQL adapter (JdbcClient). Runs against a
 * real postgres via Testcontainers so the ILIKE search and pagination behave
 * exactly as they will in production.
 *
 * <p>Hard rule 2: tests are written, not run — the human runs them.
 */
@Testcontainers
@DataJpaTest(showSql = false)
@Import({JdbcUserQueryRepository.class, FlywayTestConfig.class})
class JdbcUserQueryRepositoryTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(
            DockerImageName.parse("docker.io/library/postgres:18").asCompatibleSubstituteFor("postgres"))
            .withDatabaseName("identity")
            .withUsername("ttga")
            .withPassword("test");

    @DynamicPropertySource
    static void datasourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private UserQueryRepository queryRepository;

    @Autowired
    private JdbcClient jdbcClient;

    @BeforeEach
    void seed() {
        jdbcClient.sql("DELETE FROM users").update();
        insert("alice@example.com", "Alice", false, Instant.parse("2026-01-01T00:00:00Z"));
        insert("bob@example.com", "Bobby", true, Instant.parse("2026-02-01T00:00:00Z"));
        insert("carol@example.com", "Carol Admin", false, Instant.parse("2026-03-01T00:00:00Z"));
    }

    private void insert(String email, String displayName, boolean verified, Instant createdAt) {
        jdbcClient.sql("INSERT INTO users (id, email, display_name, password_hash, email_verified, created_at) "
                        + "VALUES (?, ?, ?, ?, ?, ?)")
                .param(1, UUID.randomUUID())
                .param(2, email)
                .param(3, displayName)
                .param(4, null)
                .param(5, verified)
                .param(6, createdAt.atOffset(java.time.ZoneOffset.UTC))
                .update();
    }

    @Test
    @DisplayName("findById returns the user or empty")
    void findById() {
        User alice = queryRepository.search("alice@", 10, 0).getFirst();

        Optional<User> found = queryRepository.findById(alice.id());
        assertThat(found).isPresent();
        assertThat(found.get().email()).isEqualTo("alice@example.com");

        assertThat(queryRepository.findById(UUID.randomUUID())).isEmpty();
    }

    @Test
    @DisplayName("search matches email or display name, case-insensitively")
    void searchMatchesEmailOrName() {
        List<User> byEmail = queryRepository.search("BOB@", 10, 0);
        assertThat(byEmail).hasSize(1);
        assertThat(byEmail.getFirst().email()).isEqualTo("bob@example.com");

        List<User> byName = queryRepository.search("admin", 10, 0);
        assertThat(byName).hasSize(1);
        assertThat(byName.getFirst().displayName()).isEqualTo("Carol Admin");
    }

    @Test
    @DisplayName("blank search returns everyone, newest first, paginated")
    void blankSearchPaginatesNewestFirst() {
        List<User> all = queryRepository.search("  ", 10, 0);
        assertThat(all).hasSize(3);
        assertThat(all).extracting(User::email)
                .containsExactly("carol@example.com", "bob@example.com", "alice@example.com");

        List<User> page = queryRepository.search("", 2, 1);
        assertThat(page).hasSize(2);
        assertThat(page).extracting(User::email)
                .containsExactly("bob@example.com", "alice@example.com");
    }

    @Test
    @DisplayName("countAll reflects the seeded rows")
    void countAll() {
        assertThat(queryRepository.countAll()).isEqualTo(3);
    }
}