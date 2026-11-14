package com.lovelace.backend.provisioning.repository;

import com.lovelace.backend.provisioning.entity.AccountProvisioningRequest;
import com.lovelace.backend.provisioning.enums.ProvisioningStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AccountProvisioningRequestRepository extends JpaRepository<AccountProvisioningRequest, Long> {

    @EntityGraph(attributePaths = "employee")
    @Query("""
                select request
                from AccountProvisioningRequest request
                join request.employee employee
                join EmployeeContract contract
                    on contract.employee = employee
                where request.status = :status
                  and request.retryCount < :maxRetryCount
                  and contract.current = true
                  and contract.startDate <= :today
            """)
    List<AccountProvisioningRequest> findEligibleForProvisioning(ProvisioningStatus status, int maxRetryCount, LocalDate today); // remover parametro de status deve ser sempre onboarding
}
