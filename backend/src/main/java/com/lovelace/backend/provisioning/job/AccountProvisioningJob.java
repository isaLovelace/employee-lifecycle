package com.lovelace.backend.provisioning.job;

import com.lovelace.backend.provisioning.service.AccountProvisioningOrchestrator;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
@RequiredArgsConstructor
public class AccountProvisioningJob {

    private final AccountProvisioningOrchestrator provisioningOrchestrator;

    @Scheduled(fixedDelayString = "${provisioning.job.delay}")
    void runJob(){
        provisioningOrchestrator.processEligibleBatch();
    }
}
