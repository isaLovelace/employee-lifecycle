package com.lovelace.backend.service;

import com.lovelace.backend.entity.Employee;
import com.lovelace.backend.entity.EmployeeStatusHistory;
import com.lovelace.backend.enums.EmployeeStatus;
import com.lovelace.backend.enums.StatusReasonCode;
import com.lovelace.backend.repository.EmployeeStatusHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Service class for managing Employee status history entities.
 */
@Service
@RequiredArgsConstructor
public class EmployeeStatusHistoryService {

    private final EmployeeStatusHistoryRepository repository;

    void recordInitialStatus(Employee employee) {

        EmployeeStatusHistory statusHistory = new EmployeeStatusHistory();
        statusHistory.setEmployee(employee);
        statusHistory.setStatus(EmployeeStatus.ONBOARDING);
        statusHistory.setReasonCode(StatusReasonCode.HIRED);

        repository.save(statusHistory);
    }

    void recordStatus(Employee employee, EmployeeStatus status, StatusReasonCode reasonCode) {
        EmployeeStatusHistory statusHistory = new EmployeeStatusHistory();
        statusHistory.setEmployee(employee);
        statusHistory.setStatus(status);
        statusHistory.setReasonCode(reasonCode);

        repository.save(statusHistory);

    }
}
