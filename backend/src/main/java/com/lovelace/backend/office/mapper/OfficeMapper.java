package com.lovelace.backend.office.mapper;

import com.lovelace.backend.office.dto.OfficeResponse;
import com.lovelace.backend.office.entity.Office;
import org.mapstruct.Mapper;

/**
 * Mapper interface for converting between Office entity and OfficeResponse DTO.
 */
@Mapper(componentModel = "spring")
public interface OfficeMapper {
    OfficeResponse toResponse(final Office office);
}
