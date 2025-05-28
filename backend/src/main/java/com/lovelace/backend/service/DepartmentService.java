package com.lovelace.backend.service;

import com.lovelace.backend.dto.DepartmentDTO;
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

    public List<DepartmentDTO> getAllDepartments() {
        return repository.findAll().stream()
                .map(mapper::toDTO)
                .toList();
    }
}
