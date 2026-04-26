package com.lovelace.backend.provisioning.service;

import com.lovelace.backend.provisioning.entity.AccountProvisioningRequest;
import com.lovelace.backend.employee.entity.Employee;
import com.lovelace.backend.provisioning.enums.ProvisioningStatus;
import com.lovelace.backend.provisioning.repository.AccountProvisioningRequestRepository;
import com.lovelace.backend.employee.service.EmployeeService;
import com.lovelace.backend.employee.statushistory.service.EmployeeStatusHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AccountProvisioningRequestProcessor {

    private final AccountProvisioningRequestRepository provisioningRepository;
    private final CompanyEmailGenerator companyEmailGenerator;
    private final EmployeeService employeeService;
    private final EmployeeStatusHistoryService employeeStatusHistoryService;

    @Transactional
    public void processRequest(final AccountProvisioningRequest provisioningRequest) {

        final Employee employee = provisioningRequest.getEmployee();
        final String companyEmail = companyEmailGenerator.generateUniqueCompanyEmail(employee);

        employeeService.updateFromProvisioning(employee, companyEmail);
        employeeStatusHistoryService.recordProvisioningCompleted(employee);
        updateProvisioningRequest(provisioningRequest);
    }

    private void updateProvisioningRequest(final AccountProvisioningRequest provisioningRequest) {
        provisioningRequest.setStatus(ProvisioningStatus.COMPLETED);
        provisioningRequest.setProcessedAt(Instant.now());
        provisioningRepository.save(provisioningRequest);
    }

}
