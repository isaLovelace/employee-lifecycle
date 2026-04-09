package com.lovelace.backend.repository;

import com.lovelace.backend.entity.Department;
import com.lovelace.backend.entity.EmployeeStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for EmployeeStatusHistory entity operations.
 */
@Repository
public interface EmployeeStatusHistoryRepository extends JpaRepository<EmployeeStatusHistory,Long> {



}
