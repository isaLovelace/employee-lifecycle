package com.lovelace.backend.department.service;

import com.lovelace.backend.department.dto.DepartmentResponse;
import com.lovelace.backend.department.entity.Department;
import com.lovelace.backend.shared.error.ErrorCode;
import com.lovelace.backend.shared.exception.ResourceNotFoundException;
import com.lovelace.backend.department.mapper.DepartmentMapper;
import com.lovelace.backend.department.repository.DepartmentRepository;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    @Transactional(readOnly = true)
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
