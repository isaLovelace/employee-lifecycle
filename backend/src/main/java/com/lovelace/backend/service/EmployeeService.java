package com.lovelace.backend.service;

import com.lovelace.backend.dto.EmployeeRequestDTO;
import com.lovelace.backend.dto.EmployeeResponseDTO;
import com.lovelace.backend.enums.EmployeeStatus;
import com.lovelace.backend.exception.ResourceNotFoundException;
import com.lovelace.backend.mapper.EmployeeMapper;
import com.lovelace.backend.entities.Employee;
import com.lovelace.backend.repository.EmployeeRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository repository;
    private final EmployeeMapper mapper;

    @Transactional(readOnly = true)
    public List<EmployeeResponseDTO> getAllActiveEmployees(){

        return repository.findByDeletedFalse().stream()
                .map(mapper::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponseDTO> getAllInactiveEmployees(){

        return repository.findByDeletedTrue().stream()
                .map(mapper::toDTO)
                .toList();
    }


    public EmployeeResponseDTO createEmployee(final EmployeeRequestDTO employeeRequestDTO) {
        Employee employeeEntity = mapper.toEntity(employeeRequestDTO);
        return mapper.toDTO(repository.save(employeeEntity));
    }

    public EmployeeResponseDTO updateEmployee(final Long id, final EmployeeRequestDTO employeeRequestDTO) {

        Employee employee = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Employee not Found"));

        employee.setFirstName(employeeRequestDTO.getFirstName());
        employee.setLastName(employeeRequestDTO.getLastName());
        employee.setEmailId(employeeRequestDTO.getEmailId());

        return mapper.toDTO(repository.save(employee));
    }

    public void softDeleteEmployee(final Long id) {
        Employee employee = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Employee not Found"));

        employee.setStatus(EmployeeStatus.TERMINATED);
        employee.setStatusChangeAt(LocalDateTime.now());

        repository.save(employee);
    }
}
