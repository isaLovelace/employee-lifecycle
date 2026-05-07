package com.lovelace.backend.contract.mapper;

import com.lovelace.backend.contract.dto.EmployeeContractInfoResponse;
import com.lovelace.backend.contract.entity.EmployeeContract;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EmployeeContractMapper {

    @Mapping(target = "contractPolicyId", source = "contractPolicy.id")
    EmployeeContractInfoResponse toContractInfoResponse(EmployeeContract contract);
}
