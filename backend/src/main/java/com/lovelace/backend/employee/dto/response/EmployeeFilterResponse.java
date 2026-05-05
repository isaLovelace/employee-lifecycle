package com.lovelace.backend.employee.dto.response;

import com.lovelace.backend.employee.enums.EmployeeStatus;
import io.swagger.v3.oas.annotations.media.Schema;


@Schema(description = "Lightweight representation of an employee used in filtered search results, containing only fields required for list display.")
public record EmployeeFilterResponse(

        @Schema(description = "The ID of the employee", example = "1")
        Long id,

        @Schema(description = "The first name of the employee", example = "John")
        String firstName,

        @Schema(description = "The last name of the employee", example = "Doe")
        String lastName,

        @Schema(description = "Current lifecycle status of the employee", example = "ACTIVE")
        EmployeeStatus status,

        @Schema(description = "The ID of the department the employee belongs to", example = "1")
        Long departmentId,

        @Schema(description = "The ID of the office where the employee is located", example = "2")
        Long officeId
) {}

