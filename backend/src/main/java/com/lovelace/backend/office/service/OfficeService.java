package com.lovelace.backend.office.service;

import com.lovelace.backend.office.dto.OfficeResponse;
import com.lovelace.backend.office.entity.Office;
import com.lovelace.backend.shared.error.ErrorCode;
import com.lovelace.backend.shared.exception.ResourceNotFoundException;
import com.lovelace.backend.office.mapper.OfficeMapper;
import com.lovelace.backend.office.repository.OfficeRepository;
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
  public Office findByIdOrThrow(final Long id) {
    return repository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.OFFICE_NOT_FOUND));
  }
}
