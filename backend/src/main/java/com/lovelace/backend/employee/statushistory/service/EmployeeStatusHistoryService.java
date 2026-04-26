package com.lovelace.backend.employee.statushistory.service;

import com.lovelace.backend.employee.entity.Employee;
import com.lovelace.backend.employee.statushistory.entity.EmployeeStatusHistory;
import com.lovelace.backend.employee.enums.EmployeeStatus;
import com.lovelace.backend.provisioning.enums.StatusReasonCode;
import com.lovelace.backend.employee.statushistory.repository.EmployeeStatusHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Service class for managing Employee status history entities.
 */
@Service
@RequiredArgsConstructor
public class EmployeeStatusHistoryService {

    private final EmployeeStatusHistoryRepository repository;

    public void recordProvisioningCompleted(Employee employee) {
        recordStatus(employee,EmployeeStatus.ACTIVE,StatusReasonCode.PROVISIONING_COMPLETED);
    }

    public void recordEmployeeHired(Employee employee) {
        recordStatus(employee,EmployeeStatus.ONBOARDING,StatusReasonCode.HIRED);
    }

    void recordStatus(final Employee employee, final EmployeeStatus status, final StatusReasonCode reasonCode) {
        EmployeeStatusHistory statusHistory = new EmployeeStatusHistory();
        statusHistory.setEmployee(employee);
        statusHistory.setStatus(status);
        statusHistory.setReasonCode(reasonCode);

        repository.save(statusHistory);
    }
}
