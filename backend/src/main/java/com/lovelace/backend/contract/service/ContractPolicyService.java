package com.lovelace.backend.contract.service;

import com.lovelace.backend.contract.dto.ContractPolicyResponse;
import com.lovelace.backend.contract.entity.ContractPolicy;
import com.lovelace.backend.contract.mapper.ContractPolicyMapper;
import com.lovelace.backend.contract.repository.ContractPolicyRepository;
import com.lovelace.backend.shared.error.ErrorCode;
import com.lovelace.backend.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service class for fetching contract policy entities.
 */
@Service
@RequiredArgsConstructor
public class ContractPolicyService {

    private final ContractPolicyRepository repository;
    private final ContractPolicyMapper mapper;

    /**
     * Retrieves all contract policies and maps them to ContractPolicyResponse DTOs.
     *
     * @return List of ContractPolicyResponse DTOs.
     */
    @Transactional(readOnly = true)
    public List<ContractPolicyResponse> getAllContractPolicies() {
        return repository.findAll().stream()
                .map(mapper::toResponse)
                .toList();
    }

    /**
     * Finds a Contract Policy by its ID or throws ResourceNotFoundException if not found.
     *
     * @param id The ID of the contract policy.
     * @return The found contract policy entity.
     * @throws ResourceNotFoundException if the contract policy is not found.
     */
    public ContractPolicy findByIdOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.CONTRACT_POLICY_NOT_FOUND));
    }
}
