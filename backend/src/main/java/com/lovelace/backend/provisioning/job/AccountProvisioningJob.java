package com.lovelace.backend.provisioning.job;

import com.lovelace.backend.provisioning.service.AccountProvisioningOrchestrator;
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
