package com.lovelace.backend.provisioning.repository;

import com.lovelace.backend.provisioning.entity.AccountProvisioningRequest;
import com.lovelace.backend.provisioning.enums.ProvisioningStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AccountProvisioningRequestRepository extends JpaRepository<AccountProvisioningRequest, Long> {

    @EntityGraph(attributePaths = "employee")
    List<AccountProvisioningRequest> findByStatusAndRetryCountLessThan(ProvisioningStatus status, int retryCount);
}
