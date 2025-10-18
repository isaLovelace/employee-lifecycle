package com.lovelace.backend.config;

import java.util.Optional;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Configuration class to enable JPA Auditing in the application.
 */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfiguration {


  /**   * Provides the current auditor (user) for auditing purposes.
   *
   * @return an AuditorAware instance that returns "SYSTEM" as the current auditor
   */
  @Bean
  public AuditorAware<String> auditorProvider() {
    return () -> Optional.of("SYSTEM");
  }
}


