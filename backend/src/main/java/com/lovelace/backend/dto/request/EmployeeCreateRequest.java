package com.lovelace.backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EmployeeCreateRequest(
    @NotBlank(message = "First name is required")
    String firstName,

    @NotBlank(message = "Last name is required")
    String lastName,

    @NotBlank(message = "email is required")
    @Email(message = "Email must be valid")
    String email,

    @NotNull(message = "Department must be attributed to the employee")
    Long departmentId,

    @NotNull(message = "Office must be attributed to the employee")
    Long officeId
) {}
