package com.lovelace.backend.service;

import com.lovelace.backend.dto.request.EmployeeCreateRequest;
import com.lovelace.backend.dto.request.EmployeeFilterRequest;
import com.lovelace.backend.dto.request.EmployeeUpdateRequest;
import com.lovelace.backend.dto.response.EmployeeResponse;
import com.lovelace.backend.entity.Department;
import com.lovelace.backend.entity.Employee;
import com.lovelace.backend.entity.Office;
import com.lovelace.backend.enums.EmployeeStatus;
import com.lovelace.backend.enums.ErrorCode;
import com.lovelace.backend.exception.DuplicatedResourceException;
import com.lovelace.backend.exception.ResourceNotFoundException;
import com.lovelace.backend.mapper.EmployeeMapper;
import com.lovelace.backend.repository.EmployeeRepository;
import com.lovelace.backend.specification.EmployeeSpecs;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Service class for managing Employee entities.
 */
@Service
@RequiredArgsConstructor
public class EmployeeService {

  private final EmployeeRepository repository;
  private final EmployeeMapper mapper;
  private final EmployeeStatusHistoryService employeeStatusHistoryService;
  private final DepartmentService departmentService;
  private final OfficeService officeService;

  /**
   * Builds dynamic employee search specification based on provided filter criteria.
   *
   * @param employeeFilterRequest employeeFilterRequest filter criteria containing optional statuses, office IDs, and
   *                              department IDs
   * @return filtered list of employees, or all employees if no valid filters provided
   * @implNote Uses Specification.where(null) as starting point. This returns a Specification object whose toPredicate()
   * returns null, meaning no WHERE conditions. Safe for .and() chaining.
   */
  @Transactional(readOnly = true)
  public List<EmployeeResponse> searchEmployeesByFilter(final EmployeeFilterRequest employeeFilterRequest) {

    // @deprecated Use Specification.unrestricted() instead when available
    // (Spring Data JPA 3.5.2+). Same effect, clearer semantics
    @Deprecated(since = "Personal note", forRemoval = true)
    Specification<Employee> spec = Specification.where(null);

    if (employeeFilterRequest.statuses() != null && !employeeFilterRequest.statuses().isEmpty()) {
      spec = spec.and(EmployeeSpecs.hasStatuses(employeeFilterRequest.statuses()));
    }
    if (employeeFilterRequest.officeIds() != null && !employeeFilterRequest.officeIds().isEmpty()) {
      spec = spec.and(EmployeeSpecs.hasOffices(employeeFilterRequest.officeIds()));
    }
    if (employeeFilterRequest.departmentIds() != null && !employeeFilterRequest.departmentIds().isEmpty()) {
      spec = spec.and(EmployeeSpecs.hasDepartments(employeeFilterRequest.departmentIds()));
    }

    return repository.findAll(spec).stream()
        .map(mapper::toResponse)
        .toList();
  }

  /**
   * Creates a new employee based on the provided request data.
   *
   * @param request EmployeeCreateRequest containing data for the new employee
   * @return EmployeeResponse representing the created employee
   */
  @Transactional
  public EmployeeResponse createEmployee(final EmployeeCreateRequest request) {

    Department department = departmentService.findByIdOrThrow(request.departmentId());
    Office office = officeService.findByIdOrThrow(request.officeId());

    Employee employee = mapper.toNewEntity(request, department, office);
    employee.setStatus(EmployeeStatus.ONBOARDING);
    Employee savedEmployee = repository.save(employee);

    employeeStatusHistoryService.recordInitialStatus(savedEmployee);

    return mapper.toResponse(savedEmployee);
  }

  /**
   * Updates an existing employee with the provided data.
   *
   * @param id      the ID of the employee to update
   * @param request EmployeeUpdateRequest containing updated data for the employee
   * @return EmployeeResponse representing the updated employee
   */
  public EmployeeResponse updateEmployee(final Long id, final EmployeeUpdateRequest request) {

    Employee employee = findByIdOrThrow(id);

    validateEmailIsUniqueIfPresent(request.email());
    setFieldIfPresentAndValid(request.departmentId(), departmentService::findByIdOrThrow, employee::setDepartment);
    setFieldIfPresentAndValid(request.officeId(), officeService::findByIdOrThrow, employee::setOffice);

    mapper.updateEmployee(request, employee);

    return mapper.toResponse(repository.save(employee));
  }

  /**
   * Soft deletes an employee by setting their status to TERMINATED.
   *
   * @param id the ID of the employee to soft delete
   */
  public void softDeleteEmployee(final Long id) {
    Employee employee = findByIdOrThrow(id);
    employee.setStatus(EmployeeStatus.TERMINATED);

    repository.save(employee);
  }


  public void updateFromProvisioning(final Employee employee, final String email) {
    employee.setEmail(email);
    employee.setStatus(EmployeeStatus.ACTIVE);
    repository.save(employee);
  }



  private Employee findByIdOrThrow(Long id) {
    return repository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.EMPLOYEE_NOT_FOUND));
  }

  private <T> void setFieldIfPresentAndValid(Long fieldId, Function<Long, T> finder, Consumer<T> setter) {
    Optional.ofNullable(fieldId)
        .map(finder)
        .ifPresent(setter);
  }

  private void validateEmailIsUniqueIfPresent(String email) {
    if (email != null && repository.existsByEmail(email)) {
      throw new DuplicatedResourceException(ErrorCode.DUPLICATED_EMAIL);
    }
  }



}
