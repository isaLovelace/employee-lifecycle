package com.lovelace.backend.department.mapper;

import com.lovelace.backend.department.dto.DepartmentResponse;
import com.lovelace.backend.department.entity.Department;
import org.mapstruct.Mapper;

/**
 * Mapper interface for converting between Department entity and DepartmentResponse DTO.
 */
@Mapper(componentModel = "spring")
public interface DepartmentMapper {

    DepartmentResponse toResponse(final Department department);
}
