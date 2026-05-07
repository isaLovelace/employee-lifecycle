package com.lovelace.backend.employee.dto.response;

import com.lovelace.backend.employee.enums.EmployeeStatus;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Company-related information of an employee.")
public record EmployeeCompanyInfoResponse(

        @Schema(description = "The company email assigned to the employee", example = "jdoe@company.com")
        String email,

        @Schema(description = "Current lifecycle status of the employee", example = "ACTIVE")
        EmployeeStatus status,

        @Schema(description = "The ID of the department the employee belongs to", example = "1")
        Long departmentId,

        @Schema(description = "The ID of the office where the employee is located", example = "2")
        Long officeId
) {}
