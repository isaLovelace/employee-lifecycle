package com.lovelace.backend.provisioning.service;

import com.lovelace.backend.employee.entity.Employee;
import com.lovelace.backend.provisioning.entity.AccountProvisioningRequest;
import com.lovelace.backend.provisioning.enums.ProvisioningStatus;
import com.lovelace.backend.provisioning.repository.AccountProvisioningRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AccountProvisioningRequestService {

    private final AccountProvisioningRequestRepository repository;

    @Transactional
    public void registerProvisioningRequest(final Employee employee)  {
        AccountProvisioningRequest provisioningRequest = new AccountProvisioningRequest();
        provisioningRequest.setEmployee(employee);
        provisioningRequest.setStatus(ProvisioningStatus.PENDING);
        provisioningRequest.setRetryCount(0);

        repository.save(provisioningRequest);
    }
}
