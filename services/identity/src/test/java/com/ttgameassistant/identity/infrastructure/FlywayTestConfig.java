package com.ttgameassistant.identity.infrastructure;

import org.springframework.boot.flyway.autoconfigure.FlywayAutoConfiguration;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.test.context.TestConfiguration;

/**
 * Enables Flyway auto-configuration inside the @DataJpaTest slice so the real
 * V0/V1 migrations run against the Testcontainers postgres.
 */
@TestConfiguration
@ImportAutoConfiguration(FlywayAutoConfiguration.class)
class FlywayTestConfig {
}