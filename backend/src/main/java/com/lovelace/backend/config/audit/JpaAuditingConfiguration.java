package com.lovelace.backend.config.audit;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Configuration class to enable JPA Auditing in the application.
 */
@Configuration
@EnableJpaAuditing( auditorAwareRef = "auditorAware")
public class JpaAuditingConfiguration {}


