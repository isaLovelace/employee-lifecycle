package com.lovelace.backend.service;

import com.lovelace.backend.dto.response.OfficeResponse;
import com.lovelace.backend.mapper.OfficeMapper;
import com.lovelace.backend.repository.OfficeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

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
}
