package com.lovelace.backend.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Data Transfer Object for creating a new Employee.")
public record EmployeeCreateRequest(

    @Schema(description = "The first name of the employee", example = "John")
    @NotBlank(message = "First name is required")
    String firstName,

    @Schema(description = "The last name of the employee", example = "Doe")
    @NotBlank(message = "Last name is required")
    String lastName,

    @Schema(description = "The email address of the employee", example = "john.doe@company.com")
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    String email,

    @Schema(description = "The phone number of the employee", example = "1234567890")
    @NotNull(message = "Phone is required")
    Long phone,

    @Schema(description = "The address of the employee", example = "123 Main St, Cityville")
    @NotBlank(message = "Address is required")
    String address,

    @Schema(description = "The ID of the department the employee belongs to", example = "1")
    @NotNull(message = "Department must be attributed to the employee")
    Long departmentId,

    @Schema(description = "The ID of the office where the employee is located", example = "1")
    @NotNull(message = "Office must be attributed to the employee")
    Long officeId
) {

}
