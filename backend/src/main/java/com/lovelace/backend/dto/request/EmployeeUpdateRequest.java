package com.lovelace.backend.dto.request;

import com.lovelace.backend.enums.EmployeeStatus;
import com.lovelace.backend.validation.NotBlankIfPresent;
import jakarta.validation.constraints.Email;

public record EmployeeUpdateRequest(

    @NotBlankIfPresent (message = "First name should not be empty or blank")
    String firstName,

    @NotBlankIfPresent (message = "Last name should not be empty or blank")
    String lastName,

    @NotBlankIfPresent (message = "Email should not be empty or blank")
    @Email(message = "Email must be valid")
    String email,

    Long phone,

    @NotBlankIfPresent (message = "Address should not be empty or blank")
    String address,

    EmployeeStatus status,

    Long departmentId,

    Long officeId
) {}
