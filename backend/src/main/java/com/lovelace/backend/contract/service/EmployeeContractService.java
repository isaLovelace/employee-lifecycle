package com.lovelace.backend.contract.service;

import com.lovelace.backend.contract.entity.ContractPolicy;
import com.lovelace.backend.contract.entity.EmployeeContract;
import com.lovelace.backend.contract.repository.EmployeeContractRepository;
import com.lovelace.backend.employee.entity.Employee;
import com.lovelace.backend.shared.error.ErrorCode;
import com.lovelace.backend.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class EmployeeContractService {

    private final EmployeeContractRepository repository;
    private final ContractPolicyService contractPolicyService;

    public void recordEmployeeContract(final Employee employee, final Long contractPolicyId, final LocalDate startDate) {
        ContractPolicy policy = contractPolicyService.findByIdOrThrow(contractPolicyId);
        EmployeeContract contract = EmployeeContract.createCurrent(employee,policy,startDate);

        repository.save(contract);
    }

    public EmployeeContract findCurrentByEmployeeIdOrThrown(final Long employeeId) {
       return repository.findCurrentByEmployeeId(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.EMPLOYEE_CONTRACT_NOT_FOUND));
    }

}
