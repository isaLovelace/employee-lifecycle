package com.lovelace.backend.contract.mapper;

import com.lovelace.backend.contract.dto.ContractPolicyResponse;
import com.lovelace.backend.contract.entity.ContractPolicy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

/**
 * Mapper interface for converting between ContractPolicy entity and ContractPolicyResponse DTO.
 */
@Mapper(componentModel = "spring")
public interface ContractPolicyMapper {

    @Mapping(target = "label", source = ".", qualifiedByName = "buildLabel")
    ContractPolicyResponse toResponse(final ContractPolicy policy);

    @Named("buildLabel")
    default String buildLabel(ContractPolicy policy) {
        return policy.getContractType().buildLabel(policy.getDurationMonths());
    }
}
