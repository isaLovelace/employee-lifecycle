package com.lovelace.backend.dto.request;

import com.lovelace.backend.enums.EmployeeStatus;
import com.lovelace.backend.validation.NotBlankIfPresent;
import jakarta.validation.constraints.Email;

/**
 * Data Transfer Object for updating an existing Employee.
 *
 * @param firstName    the first name of the employee
 * @param lastName     the last name of the employee
 * @param email        the email address of the employee
 * @param phone        the phone number of the employee
 * @param address      the address of the employee
 * @param status       the status of the employee
 * @param departmentId the ID of the department the employee belongs to
 * @param officeId     the ID of the office where the employee is located
 */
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
