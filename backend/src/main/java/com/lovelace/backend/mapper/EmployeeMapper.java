package com.lovelace.backend.mapper;

import com.lovelace.backend.dto.request.EmployeeCreateRequest;
import com.lovelace.backend.dto.response.EmployeeResponse;
import com.lovelace.backend.entity.Employee;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EmployeeMapper {

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "department", ignore = true)
  @Mapping(target = "office", ignore = true)
  Employee toEntity(final EmployeeCreateRequest employeeCreateRequest);

  @Mapping(target = "departmentId", source = "department.id")
  @Mapping(target = "officeId", source = "office.id")
  EmployeeResponse toResponse(final Employee employee);
}
