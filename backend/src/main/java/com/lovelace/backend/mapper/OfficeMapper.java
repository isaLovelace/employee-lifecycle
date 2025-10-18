package com.lovelace.backend.mapper;

import com.lovelace.backend.dto.response.OfficeResponse;
import com.lovelace.backend.entity.Office;
import org.mapstruct.Mapper;

/**
 * Mapper interface for converting between Office entity and OfficeResponse DTO.
 */
@Mapper(componentModel = "spring")
public interface OfficeMapper {
    OfficeResponse toResponse(final Office office);
}
