package com.lovelace.backend;

import static org.assertj.core.api.Assertions.assertThat;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.PostgreSQLContainer;

/**
 * Smoke test: starts the full application context on a real PostgreSQL 16.
 * Fails if Flyway does not run the migrations or if Hibernate's schema validation
 * (ddl-auto=validate) does not match the migrated schema.
 */
@SpringBootTest
class BackendApplicationIT {

  @TestConfiguration(proxyBeanMethods = false)
  static class PostgresContainerConfig {

    @Bean
    @ServiceConnection
    PostgreSQLContainer<?> postgres() {
      return new PostgreSQLContainer<>("postgres:16");
    }
  }

  @Autowired
  private Flyway flyway;

  @Test
  void contextLoadsAndAllMigrationsAreApplied() {
    assertThat(flyway.info().pending()).isEmpty();
    assertThat(flyway.info().applied()).isNotEmpty();
  }
}
