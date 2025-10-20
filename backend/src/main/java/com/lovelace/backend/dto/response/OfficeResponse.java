package com.lovelace.backend.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Data Transfer Object for Office response.")
public record OfficeResponse(

    @Schema(description = "The ID of the office", example = "1")
    Long id,

    @Schema(description = "The name of the office", example = "Headquarters")
    String name,

    @Schema(description = "The city where the office is located", example = "Coimbra")
    String city) {

}
