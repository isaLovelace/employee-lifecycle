package com.lovelace.backend.mapper;

import com.lovelace.backend.dto.OfficeDTO;
import com.lovelace.backend.entities.Office;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OfficeMapper {

    Office toEntity(final OfficeDTO officeDTO);
    OfficeDTO toDTO(final Office office);
}
