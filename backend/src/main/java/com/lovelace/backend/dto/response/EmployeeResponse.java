package com.lovelace.backend.dto.response;

import com.lovelace.backend.enums.EmployeeStatus;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for Employee response.
 *
 * @param id           the ID of the employee
 * @param firstName    the first name of the employee
 * @param lastName     the last name of the employee
 * @param email        the email address of the employee
 * @param phone        the phone number of the employee
 * @param address      the address of the employee
 * @param status       the status of the employee
 * @param departmentId the ID of the department the employee belongs to
 * @param officeId     the ID of the office where the employee is located
 * @param createdAt    the timestamp when the employee record was created
 * @param updatedAt    the timestamp when the employee record was last updated
 * @param createdBy    the user who created the employee record
 * @param updatedBy    the user who last updated the employee record
 */
public record EmployeeResponse(Long id, String firstName, String lastName, String email,
                               Long phone, String address, EmployeeStatus status,
                               Long departmentId, Long officeId, LocalDateTime createdAt,
                               LocalDateTime updatedAt, String createdBy,
                               String updatedBy) {

}

