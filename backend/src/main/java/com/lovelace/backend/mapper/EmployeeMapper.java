package com.lovelace.backend.mapper;

import com.lovelace.backend.dto.request.EmployeeCreateRequest;
import com.lovelace.backend.dto.request.EmployeeUpdateRequest;
import com.lovelace.backend.dto.response.EmployeeResponse;
import com.lovelace.backend.entity.Department;
import com.lovelace.backend.entity.Employee;
import com.lovelace.backend.entity.Office;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface EmployeeMapper {

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "status", constant = "ACTIVE")
  @Mapping(target = "department", source = "department")
  @Mapping(target = "office", source = "office")
  Employee toNewEntity(final EmployeeCreateRequest request, final Department department, final Office office);

  @Mapping(target = "departmentId", source = "department.id")
  @Mapping(target = "officeId", source = "office.id")
  EmployeeResponse toResponse(final Employee employee);


  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  void updateEmployee(EmployeeUpdateRequest request, @MappingTarget Employee entity);

}
