package com.lovelace.backend.service;

import com.lovelace.backend.dto.EmployeeCreateRequest;
import com.lovelace.backend.dto.EmployeeResponse;
import com.lovelace.backend.enums.EmployeeStatus;
import com.lovelace.backend.exception.ResourceNotFoundException;
import com.lovelace.backend.mapper.EmployeeMapper;
import com.lovelace.backend.entities.Employee;
import com.lovelace.backend.repository.EmployeeRepository;

import com.lovelace.backend.utils.EmployeeSpecs;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository repository;
    private final EmployeeMapper mapper;

    public List<EmployeeResponse> searchEmployees(final EmployeeStatus status, final Long officeId, final Long departmentId){

      Specification<Employee> spec = Specification.where(null);

      if (status != null) {
        spec = spec.and(EmployeeSpecs.hasStatus(status));
      }
      if (officeId != null) {
        spec = spec.and(EmployeeSpecs.hasOffice(officeId));
      }
      if (departmentId != null) {
        spec = spec.and(EmployeeSpecs.hasDepartment(departmentId));
      }

      return repository.findAll(spec).stream()
          .map(mapper::toDTO)
          .toList();
    }


    public EmployeeResponse createEmployee(final EmployeeCreateRequest employeeCreateRequest) {
        Employee employeeEntity = mapper.toEntity(employeeCreateRequest);
        return mapper.toDTO(repository.save(employeeEntity));
    }

    public EmployeeResponse updateEmployee(final Long id, final EmployeeCreateRequest employeeCreateRequest) {

        Employee employee = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Employee not Found"));

        employee.setFirstName(employeeCreateRequest.getFirstName());
        employee.setLastName(employeeCreateRequest.getLastName());
        employee.setEmailId(employeeCreateRequest.getEmailId());

        return mapper.toDTO(repository.save(employee));
    }

    public void softDeleteEmployee(final Long id) {
        Employee employee = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Employee not Found"));

        employee.setStatus(EmployeeStatus.TERMINATED);
        employee.setStatusChangeAt(LocalDateTime.now());

        repository.save(employee);
    }
}
