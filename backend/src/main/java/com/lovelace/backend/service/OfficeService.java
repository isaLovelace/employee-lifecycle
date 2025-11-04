package com.lovelace.backend.service;

import com.lovelace.backend.dto.response.OfficeResponse;
import com.lovelace.backend.entity.Office;
import com.lovelace.backend.enums.ErrorCode;
import com.lovelace.backend.exception.ResourceNotFoundException;
import com.lovelace.backend.mapper.OfficeMapper;
import com.lovelace.backend.repository.OfficeRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Service class for managing Office entities.
 */
@Service
@RequiredArgsConstructor
public class OfficeService {

  private final OfficeRepository repository;
  private final OfficeMapper mapper;

  /**
   * Retrieves all offices and maps them to OfficeResponse DTOs.
   *
   * @return List of OfficeResponse DTOs.
   */
  public List<OfficeResponse> getAllOffices() {
    return repository.findAll().stream()
        .map(mapper::toResponse)
        .toList();
  }

  /**
   * Finds an Office by its ID or throws ResourceNotFoundException if not found.
   *
   * @param id The ID of the office.
   * @return The found Office entity.
   * @throws ResourceNotFoundException if the office is not found.
   */
  public Office findByIdOrThrow(Long id) {
    return repository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.OFFICE_NOT_FOUND));
  }
}
