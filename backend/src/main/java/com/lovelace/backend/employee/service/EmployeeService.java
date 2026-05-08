package com.lovelace.backend.employee.service;

import com.lovelace.backend.contract.entity.EmployeeContract;
import com.lovelace.backend.contract.service.EmployeeContractService;
import com.lovelace.backend.department.service.DepartmentService;
import com.lovelace.backend.employee.dto.request.EmployeeCreateRequest;
import com.lovelace.backend.employee.dto.request.EmployeeFilterRequest;
import com.lovelace.backend.employee.dto.request.EmployeeUpdateRequest;
import com.lovelace.backend.employee.dto.response.EmployeeCreatedResponse;
import com.lovelace.backend.employee.dto.response.EmployeeDetailsResponse;
import com.lovelace.backend.employee.dto.response.EmployeeFilterResponse;
import com.lovelace.backend.department.entity.Department;
import com.lovelace.backend.employee.entity.Employee;
import com.lovelace.backend.office.entity.Office;
import com.lovelace.backend.employee.enums.EmployeeStatus;
import com.lovelace.backend.provisioning.service.AccountProvisioningRequestService;
import com.lovelace.backend.shared.error.ErrorCode;
import com.lovelace.backend.shared.exception.ResourceNotFoundException;
import com.lovelace.backend.employee.mapper.EmployeeMapper;
import com.lovelace.backend.office.service.OfficeService;
import com.lovelace.backend.employee.repository.EmployeeRepository;
import com.lovelace.backend.employee.statushistory.service.EmployeeStatusHistoryService;
import com.lovelace.backend.employee.specification.EmployeeSpecs;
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
  private final AccountProvisioningRequestService accountProvisioningRequestService;
  private final EmployeeStatusHistoryService employeeStatusHistoryService;
  private final DepartmentService departmentService;
  private final OfficeService officeService;
  private final EmployeeContractService employeeContractService;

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
  public List<EmployeeFilterResponse> searchEmployeesByFilter(final EmployeeFilterRequest employeeFilterRequest) {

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
        .map(mapper::toFilterResponse)
        .toList();
  }

  /**
   * Creates a new employee based on the provided request data.
   *
   * @param request EmployeeCreateRequest containing data for the new employee
   * @return EmployeeResponse representing the created employee
   */
  @Transactional
  public EmployeeCreatedResponse createEmployee(final EmployeeCreateRequest request) {

    final Employee savedEmployee = createOnboardingEmployee(request);

    employeeStatusHistoryService.recordEmployeeHired(savedEmployee);
    accountProvisioningRequestService.registerProvisioningRequest(savedEmployee);
    employeeContractService.recordEmployeeContract(savedEmployee, request.contractPolicyId(), request.contractStartDate());

    return mapper.toCreatedResponse(savedEmployee);
  }

  /**
   * Retrieves detailed information about an employee, including
   * their current active contract information.
   *
   * <p>This operation is read-only and aggregates data from both
   * the employee and employee contract domains to build the
   * employee details response.</p>
   *
   * @param id the identifier of the employee
   * @return a detailed response containing personal, company,
   *         and current contract information
   * @throws ResourceNotFoundException if the employee or current employee contract cannot be found
   */
  @Transactional(readOnly = true)
  public EmployeeDetailsResponse getEmployeeDetails(final Long id) {
    final Employee employee = findByIdOrThrow(id);
    final EmployeeContract contract = employeeContractService.findCurrentByEmployeeIdOrThrown(employee.getId());

    return mapper.toDetailsResponse(employee,contract);
  }

  /**
   * Updates an existing employee with the provided data.
   *
   * @param id      the ID of the employee to update
   * @param request EmployeeUpdateRequest containing updated data for the employee
   * @return EmployeeResponse representing the updated employee
   */
  public EmployeeFilterResponse updateEmployee(final Long id, final EmployeeUpdateRequest request) {

    final Employee employee = findByIdOrThrow(id);

    setFieldIfPresentAndValid(request.departmentId(), departmentService::findByIdOrThrow, employee::setDepartment);
    setFieldIfPresentAndValid(request.officeId(), officeService::findByIdOrThrow, employee::setOffice);

    mapper.updateEmployee(request, employee);

    return mapper.toFilterResponse(repository.save(employee));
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

  private Employee createOnboardingEmployee(final EmployeeCreateRequest request) {
    Department department = departmentService.findByIdOrThrow(request.departmentId());
    Office office = officeService.findByIdOrThrow(request.officeId());

    Employee employee = mapper.toNewEntity(request, department, office);
    employee.setStatus(EmployeeStatus.ONBOARDING);
    return  repository.save(employee);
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

}
