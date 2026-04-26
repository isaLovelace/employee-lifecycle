package com.lovelace.backend.repository;

import com.lovelace.backend.entity.AccountProvisioningRequest;
import com.lovelace.backend.enums.ProvisioningStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AccountProvisioningRequestRepository extends JpaRepository<AccountProvisioningRequest, Long> {

    List<AccountProvisioningRequest> findByStatusAndRetryCountLessThan(ProvisioningStatus status, int retryCount);
}
