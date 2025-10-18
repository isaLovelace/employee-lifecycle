package com.lovelace.backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Data Transfer Object for creating a new Employee.
 *
 * @param firstName    the first name of the employee
 * @param lastName     the last name of the employee
 * @param email        the email address of the employee
 * @param phone        the phone number of the employee
 * @param address      the address of the employee
 * @param departmentId the ID of the department the employee belongs to
 * @param officeId     the ID of the office where the employee is located
 */
public record EmployeeCreateRequest(
    @NotBlank(message = "First name is required")
    String firstName,

    @NotBlank(message = "Last name is required")
    String lastName,

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    String email,

    @NotNull(message= "Phone is required" )
    Long phone,

    @NotBlank(message = "Address is required")
    String address,

    @NotNull(message = "Department must be attributed to the employee")
    Long departmentId,

    @NotNull(message = "Office must be attributed to the employee")
    Long officeId
) {}
