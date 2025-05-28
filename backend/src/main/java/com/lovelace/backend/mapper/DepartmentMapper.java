package com.lovelace.backend.mapper;

import com.lovelace.backend.dto.DepartmentDTO;
import com.lovelace.backend.entities.Department;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DepartmentMapper {
    Department toEntity(final DepartmentDTO departmentDTO);
    DepartmentDTO toDTO(final Department department);
}
