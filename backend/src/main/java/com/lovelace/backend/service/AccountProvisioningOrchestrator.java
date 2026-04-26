package com.lovelace.backend.service;

import com.lovelace.backend.entity.AccountProvisioningRequest;
import com.lovelace.backend.enums.ProvisioningStatus;
import com.lovelace.backend.repository.AccountProvisioningRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountProvisioningOrchestrator {

    private static final int MAX_RETRIES = 3;

    private final AccountProvisioningRequestProcessor processor;
    private final AccountProvisioningRequestRepository provisioningRepository;
    private final AccountProvisioningFailureHandler failureHandler;

    public void processPendingBatch() {

        log.info("Starting provisioning batch");

        final List<AccountProvisioningRequest> pendingRequests =
                provisioningRepository.findByStatusAndRetryCountLessThan(ProvisioningStatus.PENDING, MAX_RETRIES);

        log.info("Found {} pending provisioning requests", pendingRequests.size());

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
