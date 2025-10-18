package com.lovelace.backend.service;

import com.lovelace.backend.dto.response.OfficeResponse;
import com.lovelace.backend.entity.Office;
import com.lovelace.backend.exception.ResourceNotFoundException;
import com.lovelace.backend.mapper.OfficeMapper;
import com.lovelace.backend.repository.OfficeRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OfficeService {

    private final OfficeRepository repository;
    private final OfficeMapper mapper;

    public List<OfficeResponse> getAllOffices() {
        return repository.findAll().stream()
                .map(mapper::toResponse)
                .toList();
    }

  public Office findByIdOrThrow(Long id) {
    return repository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Office not Found"));
  }
}
