package com.lovelace.backend.mapper;

import com.lovelace.backend.dto.response.OfficeResponse;
import com.lovelace.backend.entities.Office;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OfficeMapper {

    Office toEntity(final OfficeResponse officeResponse);
    OfficeResponse toResponse(final Office office);
}
