package com.lovelace.backend.dto.response;

import com.lovelace.backend.enums.EmployeeStatus;
import java.time.LocalDateTime;

public record EmployeeResponse(Long id, String firstName, String lastName, String emailId,
                               EmployeeStatus status, LocalDateTime statusChangeAt,
                               Long departmentId, Long officeId) {

}

