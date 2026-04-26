package com.lovelace.backend.employee.dto.response;

import com.lovelace.backend.employee.enums.EmployeeStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;


@Schema(description = "Data Transfer Object for Employee response.")
public record EmployeeResponse(

    @Schema(description = "The ID of the employee", example = "1")
    Long id,

    @Schema(description = "The first name of the employee", example = "John")
    String firstName,

    @Schema(description = "The last name of the employee", example = "Doe")
    String lastName,

    @Schema(description = "The email address of the employee", example = "john.doe@company.com")
    String email,

    @Schema(description = "The phone number of the employee", example = "1234567890")
    String phone,

    @Schema(description = "The address of the employee", example = "123 Main St, Cityville")
    String address,

    @Schema(description = "The status of the employee", example="ACTIVE")
    EmployeeStatus status,

    @Schema(description = "The ID of the department the employee belongs to", example = "1")
    Long departmentId,

    @Schema(description = "The ID of the office where the employee is located", example = "1")
    Long officeId,

    @Schema(description = "The timestamp when the employee record was created", example = "2024-01-01T12:00:00Z")
    Instant createdAt,

    @Schema(description = "The timestamp when the employee record was last updated", example = "2024-01-02T15:30:00Z")
    Instant updatedAt,

    @Schema(description = "The user who created the employee record", example = "admin")
    String createdBy,

    @Schema(description = "The user who last updated the employee record", example = "editor")
    String updatedBy) {

}

