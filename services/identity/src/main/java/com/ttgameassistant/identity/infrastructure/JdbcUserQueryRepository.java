package com.ttgameassistant.identity.infrastructure;

import com.ttgameassistant.identity.domain.User;
import com.ttgameassistant.identity.domain.UserQueryRepository;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Read-side adapter: hand-written SQL via Spring's {@link JdbcClient}.
 * Explicit column list, no ORM session — the "SQL for output" half of the
 * ORM-input / SQL-output split (task P1-1 decision).
 */
@Component
class JdbcUserQueryRepository implements UserQueryRepository {

    private static final String COLUMNS =
            "id, email, display_name, password_hash, email_verified, created_at";

    private final JdbcClient jdbcClient;

    JdbcUserQueryRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public Optional<User> findById(UUID id) {
        return jdbcClient.sql("SELECT " + COLUMNS + " FROM users WHERE id = :id")
                .param("id", id)
                .query(JdbcUserQueryRepository::mapRow)
                .optional();
    }

    @Override
    public List<User> search(String query, int limit, int offset) {
        if (query == null || query.isBlank()) {
            return jdbcClient.sql("SELECT " + COLUMNS + " FROM users ORDER BY created_at DESC LIMIT :limit OFFSET :offset")
                    .param("limit", limit)
                    .param("offset", offset)
                    .query(JdbcUserQueryRepository::mapRow)
                    .list();
        }
        return jdbcClient.sql("SELECT " + COLUMNS + " FROM users "
                        + "WHERE email ILIKE :pattern OR display_name ILIKE :pattern "
                        + "ORDER BY created_at DESC LIMIT :limit OFFSET :offset")
                .param("pattern", "%" + query.trim() + "%")
                .param("limit", limit)
                .param("offset", offset)
                .query(JdbcUserQueryRepository::mapRow)
                .list();
    }

    @Override
    public long countAll() {
        Long count = jdbcClient.sql("SELECT COUNT(*) FROM users")
                .query(Long.class)
                .single();
        return count == null ? 0 : count;
    }

    private static User mapRow(java.sql.ResultSet rs, int rowNum) throws java.sql.SQLException {
        java.sql.Timestamp ts = rs.getTimestamp("created_at");
        Instant createdAt = ts != null ? ts.toInstant() : null;
        return new User(
                rs.getObject("id", UUID.class),
                rs.getString("email"),
                rs.getString("display_name"),
                rs.getString("password_hash"),
                rs.getBoolean("email_verified"),
                createdAt
        );
    }
}