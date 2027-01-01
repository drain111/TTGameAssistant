package com.ttgameassistant.identity.infrastructure;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * JPA persistence adapter for the User aggregate. Maps to the `users` table
 * created by Flyway V1__users.sql. Kept separate from the domain record so
 * persistence concerns never leak into domain/.
 */
@Entity
@Table(name = "users")
class UserEntity {

    @Id
    private UUID id;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "display_name", nullable = false)
    private String displayName;

    @Column(name = "password_hash")
    private String passwordHash;

    @Column(name = "email_verified", nullable = false)
    private boolean emailVerified;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected UserEntity() {
        // JPA requires a no-arg constructor.
    }

    UserEntity(UUID id, String email, String displayName, String passwordHash, boolean emailVerified, Instant createdAt) {
        this.id = id;
        this.email = email;
        this.displayName = displayName;
        this.passwordHash = passwordHash;
        this.emailVerified = emailVerified;
        this.createdAt = createdAt;
    }

    static UserEntity fromDomain(com.ttgameassistant.identity.domain.User user) {
        return new UserEntity(
                user.id(),
                user.email(),
                user.displayName(),
                user.passwordHash(),
                user.emailVerified(),
                user.createdAt()
        );
    }

    com.ttgameassistant.identity.domain.User toDomain() {
        return new com.ttgameassistant.identity.domain.User(
                id,
                email,
                displayName,
                passwordHash,
                emailVerified,
                createdAt
        );
    }
}