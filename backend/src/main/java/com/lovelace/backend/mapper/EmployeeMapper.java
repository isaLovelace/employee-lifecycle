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

/**
 * Mapper interface for converting between Employee entity and Employee DTOs.
 */
@Mapper(componentModel = "spring")
public interface EmployeeMapper {

  /**
   * Converts an EmployeeCreateRequest DTO to a new Employee entity.
   *
   * @param request    the EmployeeCreateRequest DTO
   * @param department the Department entity associated with the employee
   * @param office     the Office entity associated with the employee
   * @return a new Employee entity
   */
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "status", constant = "ACTIVE")
  @Mapping(target = "department", source = "department")
  @Mapping(target = "office", source = "office")
  Employee toNewEntity(final EmployeeCreateRequest request, final Department department, final Office office);

  /**
   * Converts an Employee entity to an EmployeeResponse DTO.
   *
   * @param employee the Employee entity
   * @return the EmployeeResponse DTO
   */
  @Mapping(target = "departmentId", source = "department.id")
  @Mapping(target = "officeId", source = "office.id")
  EmployeeResponse toResponse(final Employee employee);

/**
   * Updates an existing Employee entity with values from an EmployeeUpdateRequest DTO.
   * Only non-null properties from the request will be updated in the entity.
   *
   * @param request the EmployeeUpdateRequest DTO
   * @param entity  the existing Employee entity to be updated
   */
  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  void updateEmployee(EmployeeUpdateRequest request, @MappingTarget Employee entity);

}
