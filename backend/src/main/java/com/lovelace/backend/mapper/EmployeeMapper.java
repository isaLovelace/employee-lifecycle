package com.lovelace.backend.mapper;

import com.lovelace.backend.dto.EmployeeCreateRequest;
import com.lovelace.backend.dto.EmployeeResponse;
import com.lovelace.backend.entities.Employee;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface EmployeeMapper {

    Employee toEntity(final EmployeeCreateRequest employeeCreateRequest);
    EmployeeResponse toDTO(final Employee employee);
}
