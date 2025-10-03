package com.lovelace.backend.dto.request;

import com.lovelace.backend.enums.EmployeeStatus;
import jakarta.validation.constraints.Email;

public record EmployeeUpdateRequest(
    String firstName,

    String lastName,

    @Email(message = "Email must be valid")
    String emailId,

    EmployeeStatus status,

    Long departmentId,

    Long officeId
) {}
