package com.lovelace.backend.config.audit;

import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component("auditorAware")
public class ActorAware implements AuditorAware<String> {

    @Override
    public Optional<String> getCurrentAuditor() {
        return Optional.ofNullable(ActorContextHolder.getActor()).or(() -> Optional.of("SYSTEM"));
    }
}
