package com.lovelace.backend.mapper;

import com.lovelace.backend.dto.response.DepartmentResponse;
import com.lovelace.backend.entities.Department;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DepartmentMapper {
    Department toEntity(final DepartmentResponse departmentResponse);
    DepartmentResponse toResponse(final Department department);
}
