package com.lovelace.backend.employee.dto.request;

import com.lovelace.backend.employee.enums.EmployeeStatus;
import com.lovelace.backend.shared.validation.NotBlankIfPresent;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;

@Schema(description = "Data Transfer Object for updating Employee details.")
public record EmployeeUpdateRequest(

    @Schema(description = "The first name of the employee", example = "John")
    @NotBlankIfPresent (message = "First name should not be empty or blank")
    String firstName,

    @Schema(description = "The last name of the employee", example = "Doe")
    @NotBlankIfPresent (message = "Last name should not be empty or blank")
    String lastName,

    @Schema(description = "The email address of the employee", example = "john.doe@company.com")
    @NotBlankIfPresent (message = "Email should not be empty or blank")
    @Email(message = "Email must be valid")
    String email,

    @Schema(description = "The phone number of the employee", example = "1234567890")
    String phone,

    @Schema(description = "The address of the employee", example = "123 Main St, Cityville")
    @NotBlankIfPresent (message = "Address should not be empty or blank")
    String address,

    @Schema(description = "The status of the employee", example="ACTIVE")
    EmployeeStatus status,

    @Schema(description = "The ID of the department the employee belongs to", example = "1")
    Long departmentId,

    @Schema(description = "The ID of the office where the employee is located", example = "1")
    Long officeId
) {

}
