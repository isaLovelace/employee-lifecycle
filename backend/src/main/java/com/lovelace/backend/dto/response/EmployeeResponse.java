package com.lovelace.backend.dto.response;

import com.lovelace.backend.enums.EmployeeStatus;

public record EmployeeResponse(Long id, String firstName, String lastName, String email,
                               EmployeeStatus status, Long departmentId, Long officeId) {

}

