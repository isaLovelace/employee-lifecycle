package com.lovelace.backend.contract.repository;

import com.lovelace.backend.contract.entity.ContractPolicy;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContractPolicyRepository extends JpaRepository<ContractPolicy, Long> {
}
