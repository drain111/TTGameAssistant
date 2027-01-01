package com.ttgameassistant.identity.application;

import com.ttgameassistant.identity.domain.AuthService;
import com.ttgameassistant.identity.domain.EmailAlreadyRegisteredException;
import com.ttgameassistant.identity.domain.PasswordEncoder;
import com.ttgameassistant.identity.domain.User;
import com.ttgameassistant.identity.domain.UserRepository;

import java.time.Clock;
import java.util.Optional;
import java.util.UUID;

/**
 * Default implementation of {@link AuthService}. Keeps business logic out of the
 * api layer — controllers stay thin: parse/validate → delegate → return.
 *
 * <p>Constructor injection: all dependencies are explicit, immutable, and testable
 * without Spring.
 */
class DefaultAuthService implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    DefaultAuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, Clock clock) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    @Override
    public User register(String email, String plaintextPassword, String displayName) {
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyRegisteredException(email);
        }

        String hashed = passwordEncoder.encode(plaintextPassword);
        UUID id = UUID.randomUUID();

        User user = User.unverified(id, email, displayName, hashed, clock.instant());
        return userRepository.save(user);
    }

    @Override
    public Optional<User> login(String email, String plaintextPassword) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            return Optional.empty();
        }

        User user = userOpt.get();
        String storedHash = user.passwordHash();
        if (storedHash == null) {
            return Optional.empty();
        }

        boolean matches = passwordEncoder.matches(plaintextPassword, storedHash);
        return matches ? Optional.of(user) : Optional.empty();
    }
}