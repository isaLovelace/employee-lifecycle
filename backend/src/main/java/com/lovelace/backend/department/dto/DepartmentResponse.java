package com.lovelace.backend.department.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Data Transfer Object for Department response.")
public record DepartmentResponse(

    @Schema(description = "The ID of the department", example = "1")
    Long id,
    @Schema(description = "The name of the department", example = "Human Resources")
    String name) {

}
