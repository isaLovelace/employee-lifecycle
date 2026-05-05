package com.lovelace.backend.employee.dto.response;

import com.lovelace.backend.employee.enums.EmployeeStatus;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response returned after successfully creating an employee, containing the generated identifier and initial status.")
public record EmployeeCreatedResponse(

        @Schema(description = "The ID of the created employee", example = "1")
        Long id,
        @Schema(description = "System-assigned initial lifecycle status of the employee", example = "ONBOARDING")
        EmployeeStatus status
) {}
