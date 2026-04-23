package com.lovelace.backend.service;

import com.lovelace.backend.enums.ProvisioningStatus;
import com.lovelace.backend.repository.AccountProvisioningRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccountProvisioningOrchestrator {

    private final AccountProvisioningRequestProcessor processor;
    private final AccountProvisioningRequestRepository provisioningRepository;

    public void processPendingBatch() {
        provisioningRepository.findByStatus(ProvisioningStatus.PENDING)
                .forEach(processor::processRequest);
    }
}
