package com.lovelace.backend.service;

import com.lovelace.backend.entity.AccountProvisioningRequest;
import com.lovelace.backend.entity.Employee;
import com.lovelace.backend.enums.EmployeeStatus;
import com.lovelace.backend.enums.ProvisioningStatus;
import com.lovelace.backend.enums.StatusReasonCode;
import com.lovelace.backend.repository.AccountProvisioningRequestRepository;
import com.lovelace.backend.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AccountProvisioningRequestProcessor {

    private static final String EMAIL_DOMAIN = "@company.com";

    private final AccountProvisioningRequestRepository provisioningRepository;
    private final EmployeeRepository employeeRepository;
    private final EmployeeService employeeService;
    private final EmployeeStatusHistoryService employeeStatusHistoryService;

    @Transactional
    public void processRequest(AccountProvisioningRequest provisioningRequest) {

        final String emailCompany = generateCompanyEmail(provisioningRequest);
        final Employee employee = provisioningRequest.getEmployee();

        employeeService.updateFromProvisioning(employee, emailCompany);
        employeeStatusHistoryService.recordStatus(employee, EmployeeStatus.ACTIVE, StatusReasonCode.PROVISIONING_COMPLETED);
        updateProvisioningRequest(provisioningRequest);
    }

    private void updateProvisioningRequest(AccountProvisioningRequest provisioningRequest) {
        provisioningRequest.setStatus(ProvisioningStatus.COMPLETED);
        provisioningRequest.setProcessedAt(Instant.now());
        provisioningRepository.save(provisioningRequest);
    }

    private String generateCompanyEmail(AccountProvisioningRequest provisioningRequest) {
        final String baseEmail = generateBaseEmail(provisioningRequest);
        return ensureEmailUniqueness(baseEmail);
    }


    private String generateBaseEmail(AccountProvisioningRequest accountProvisioningRequest) {
        String firstLetter = accountProvisioningRequest.getEmployee().getFirstName().substring(0, 1);
        String lastName = accountProvisioningRequest.getEmployee().getLastName();

        return firstLetter + lastName;
    }

    private String ensureEmailUniqueness(String baseEmail) {

        int index = 1;
        String email = baseEmail + EMAIL_DOMAIN;

        while (employeeRepository.existsByEmail(email)) {
            email = baseEmail + index + EMAIL_DOMAIN;
            index = index + 1;
        }

        return email;
    }


}
