package com.lovelace.backend.contract.repository;

import com.lovelace.backend.contract.entity.EmployeeContract;
import com.lovelace.backend.employee.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmployeeContractRepository extends JpaRepository<EmployeeContract, Long> {
    Optional<EmployeeContract> findCurrentByEmployee(Employee employee);
}
