package com.lovelace.backend.provisioning.service;

import com.lovelace.backend.provisioning.entity.AccountProvisioningRequest;
import com.lovelace.backend.provisioning.enums.ProvisioningStatus;
import com.lovelace.backend.provisioning.repository.AccountProvisioningRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountProvisioningFailureHandler {

    private static final int MAX_RETRIES = 3;

    private final AccountProvisioningRequestRepository repository;

    @Transactional
    void handleFailure(final AccountProvisioningRequest request, final Exception exception) {

        final int currentRetryCount = request.getRetryCount() + 1;

        log.warn("Provisioning failed for request {}. Retry count is now {} ",
                request.getId(), currentRetryCount, exception);

        request.setRetryCount(currentRetryCount);
        request.setProcessedAt(Instant.now());
        request.setErrorMessage(exception.getMessage());

        if (request.getRetryCount() >= MAX_RETRIES) {
            request.setStatus(ProvisioningStatus.FAILED);
            log.error("Provisioning permanently failed for request {}", request.getId());
        }

        repository.save(request);
    }
}
