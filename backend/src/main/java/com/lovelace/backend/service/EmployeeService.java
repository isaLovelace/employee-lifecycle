package com.lovelace.backend.service;

import com.lovelace.backend.dto.request.EmployeeCreateRequest;
import com.lovelace.backend.dto.request.EmployeeFilterRequest;
import com.lovelace.backend.dto.response.EmployeeResponse;
import com.lovelace.backend.enums.EmployeeStatus;
import com.lovelace.backend.exception.ResourceNotFoundException;
import com.lovelace.backend.mapper.EmployeeMapper;
import com.lovelace.backend.entity.Employee;
import com.lovelace.backend.repository.EmployeeRepository;

import com.lovelace.backend.utils.EmployeeSpecs;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {

  private final EmployeeRepository repository;
  private final EmployeeMapper mapper;

  /**
   * Builds dynamic employee search specification based on provided filter criteria.
   *
   * @param employeeFilterRequest employeeFilterRequest filter criteria containing
   *                              optional statuses, office IDs, and department IDs
   * @return filtered list of employees, or all employees if no valid filters provided
   * @implNote Uses Specification.where(null) as starting point. This returns a
   * Specification object whose toPredicate() returns null, meaning no WHERE conditions.
   * Safe for .and() chaining.
   */
  public List<EmployeeResponse> searchEmployeesByFilter(
      final EmployeeFilterRequest employeeFilterRequest) {

    // @deprecated Use Specification.unrestricted() instead when available
    // (Spring Data JPA 3.5.2+). Same effect, clearer semantics
    @Deprecated(since = "Personal note", forRemoval = false)
    Specification<Employee> spec = Specification.where(null);

    if (employeeFilterRequest.statuses() != null && !employeeFilterRequest.statuses()
        .isEmpty()) {
      spec = spec.and(EmployeeSpecs.hasStatuses(employeeFilterRequest.statuses()));
    }
    if (employeeFilterRequest.officeIds() != null && !employeeFilterRequest.officeIds()
        .isEmpty()) {
      spec = spec.and(EmployeeSpecs.hasOffices(employeeFilterRequest.officeIds()));
    }
    if (employeeFilterRequest.departmentIds() != null
        && !employeeFilterRequest.departmentIds().isEmpty()) {
      spec = spec.and(
          EmployeeSpecs.hasDepartments(employeeFilterRequest.departmentIds()));
    }

    return repository.findAll(spec).stream()
        .map(mapper::toResponse)
        .toList();
  }


  public EmployeeResponse createEmployee(
      final EmployeeCreateRequest employeeCreateRequest) {
    Employee employeeEntity = mapper.toEntity(employeeCreateRequest);
    return mapper.toResponse(repository.save(employeeEntity));
  }

  public EmployeeResponse updateEmployee(final Long id,
      final EmployeeCreateRequest employeeCreateRequest) {

    Employee employee = repository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Employee not Found"));

    employee.setFirstName(employeeCreateRequest.firstName());
    employee.setLastName(employeeCreateRequest.lastName());
    employee.setEmail(employeeCreateRequest.email());

    return mapper.toResponse(repository.save(employee));
  }

  public void softDeleteEmployee(final Long id) {
    Employee employee = repository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Employee not Found"));

    employee.setStatus(EmployeeStatus.TERMINATED);

    repository.save(employee);
  }
}
