package com.lovelace.backend.config;

import com.lovelace.backend.service.AccountProvisioningOrchestrator;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
public class AccountProvisioningJob {

    private AccountProvisioningOrchestrator provisioningOrchestrator;

    @Scheduled() //TODO implement envVar
    public void runJob(){
        provisioningOrchestrator.processPendingBatch();
    }
}
