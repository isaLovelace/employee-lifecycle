package com.lovelace.backend.service;

import com.lovelace.backend.dto.response.DepartmentResponse;
import com.lovelace.backend.entity.Department;
import com.lovelace.backend.exception.ResourceNotFoundException;
import com.lovelace.backend.mapper.DepartmentMapper;
import com.lovelace.backend.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentService {

  private final DepartmentRepository repository;
  private final DepartmentMapper mapper;

  public List<DepartmentResponse> getAllDepartments() {
    return repository.findAll().stream()
        .map(mapper::toResponse)
        .toList();
  }

  public Department findByIdOrThrow(Long id) {
    return repository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Department not Found"));
  }
}
