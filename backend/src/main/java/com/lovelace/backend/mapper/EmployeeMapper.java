package com.lovelace.backend.mapper;

import com.lovelace.backend.dto.EmployeeRequestDTO;
import com.lovelace.backend.dto.EmployeeResponseDTO;
import com.lovelace.backend.entities.Employee;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface EmployeeMapper {

    Employee toEntity(final EmployeeRequestDTO employeeRequestDTO);
    EmployeeResponseDTO toDTO(final Employee employee);
}
