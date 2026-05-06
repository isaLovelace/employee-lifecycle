package com.lovelace.backend.provisioning.service;

import com.lovelace.backend.provisioning.entity.AccountProvisioningRequest;
import com.lovelace.backend.provisioning.enums.ProvisioningStatus;
import com.lovelace.backend.provisioning.repository.AccountProvisioningRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountProvisioningOrchestrator {

    private static final int MAX_RETRIES = 3;

    private final AccountProvisioningRequestProcessor processor;
    private final AccountProvisioningRequestRepository provisioningRepository;
    private final AccountProvisioningFailureHandler failureHandler;

    public void processEligibleBatch() {

        log.info("Starting provisioning batch");

        final List<AccountProvisioningRequest> pendingRequests =
                provisioningRepository.findEligibleForProvisioning(ProvisioningStatus.PENDING, MAX_RETRIES, LocalDate.now());

        log.info("Found {} eligible provisioning requests", pendingRequests.size());

        pendingRequests.forEach(request -> {
            try {
                processor.processRequest(request);
            } catch (RuntimeException exception) {
                failureHandler.handleFailure(request, exception);
            }
        });

        log.info("Finished provisioning batch");
    }
}
