package com.lovelace.backend.service;

import com.lovelace.backend.dto.response.DepartmentResponse;
import com.lovelace.backend.entity.Department;
import com.lovelace.backend.enums.ErrorCode;
import com.lovelace.backend.exception.ResourceNotFoundException;
import com.lovelace.backend.mapper.DepartmentMapper;
import com.lovelace.backend.repository.DepartmentRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Service class for managing Department entities.
 */
@Service
@RequiredArgsConstructor
public class DepartmentService {

  private final DepartmentRepository repository;
  private final DepartmentMapper mapper;

  /**
   * Retrieves all departments and maps them to DepartmentResponse DTOs.
   *
   * @return List of DepartmentResponse DTOs.
   */
  public List<DepartmentResponse> getAllDepartments() {
    return repository.findAll().stream()
        .map(mapper::toResponse)
        .toList();
  }

/**
   * Finds a Department by its ID or throws ResourceNotFoundException if not found.
   *
   * @param id The ID of the department.
   * @return The found Department entity.
   * @throws ResourceNotFoundException if the department is not found.
   */
  public Department findByIdOrThrow(Long id) {
    return repository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.DEPARTMENT_NOT_FOUND));
  }
}
