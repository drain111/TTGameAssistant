package com.ttgameassistant.identity.application;

import com.ttgameassistant.identity.domain.AuthService;
import com.ttgameassistant.identity.domain.PasswordEncoder;
import com.ttgameassistant.identity.domain.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Wires the application service layer. Constructor injection — dependencies are
 * explicit, immutable, and testable without Spring.
 *
 * <p>This config lives in the same package as {@link DefaultAuthService} so the
 * implementation class can remain package-private.
 */
@Configuration
class ApplicationServiceConfig {

    @Bean
    AuthService authService(UserRepository userRepository, PasswordEncoder passwordEncoder, Clock clock) {
        return new DefaultAuthService(userRepository, passwordEncoder, clock);
    }
}