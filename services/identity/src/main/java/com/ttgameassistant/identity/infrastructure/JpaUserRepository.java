package com.ttgameassistant.identity.infrastructure;

import com.ttgameassistant.identity.domain.User;
import com.ttgameassistant.identity.domain.UserRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/**
 * Adapter implementing the domain port {@link UserRepository} on top of Spring
 * Data JPA. The domain never sees Spring Data types.
 */
@Component
class JpaUserRepository implements UserRepository {

    private final SpringDataUserRepository springData;

    JpaUserRepository(SpringDataUserRepository springData) {
        this.springData = springData;
    }

    @Override
    public User save(User user) {
        return springData.save(UserEntity.fromDomain(user)).toDomain();
    }

    @Override
    public Optional<User> findById(UUID id) {
        return springData.findById(id).map(UserEntity::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return springData.findByEmail(email).map(UserEntity::toDomain);
    }

    @Override
    public boolean existsByEmail(String email) {
        return springData.existsByEmail(email);
    }
}