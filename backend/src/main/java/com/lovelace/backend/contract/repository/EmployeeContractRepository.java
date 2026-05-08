package com.lovelace.backend.contract.repository;

import com.lovelace.backend.contract.entity.EmployeeContract;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmployeeContractRepository extends JpaRepository<EmployeeContract, Long> {
    Optional<EmployeeContract> findCurrentByEmployeeId(Long employeeId);
}
