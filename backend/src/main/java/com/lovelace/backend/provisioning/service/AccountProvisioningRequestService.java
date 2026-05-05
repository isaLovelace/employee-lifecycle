package com.lovelace.backend.provisioning.service;

import com.lovelace.backend.employee.entity.Employee;
import com.lovelace.backend.provisioning.entity.AccountProvisioningRequest;
import com.lovelace.backend.provisioning.repository.AccountProvisioningRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccountProvisioningRequestService {

    private final AccountProvisioningRequestRepository repository;

    public void registerProvisioningRequest(final Employee employee) {
        AccountProvisioningRequest request = AccountProvisioningRequest.pendingFor(employee);
        repository.save(request);
    }
}
