package com.lovelace.backend.mapper;

import com.lovelace.backend.dto.response.DepartmentResponse;
import com.lovelace.backend.entity.Department;
import org.mapstruct.Mapper;

/**
 * Mapper interface for converting between Department entity and DepartmentResponse DTO.
 */
@Mapper(componentModel = "spring")
public interface DepartmentMapper {

    DepartmentResponse toResponse(final Department department);
}
