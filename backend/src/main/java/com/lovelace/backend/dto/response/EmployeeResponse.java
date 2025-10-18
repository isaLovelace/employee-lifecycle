package com.lovelace.backend.dto.response;

import com.lovelace.backend.enums.EmployeeStatus;
import java.time.LocalDateTime;

public record EmployeeResponse(Long id, String firstName, String lastName, String email,
                               Long phone, String address, EmployeeStatus status,
                               Long departmentId, Long officeId, LocalDateTime createdAt,
                               LocalDateTime updatedAt, String createdBy,
                               String updatedBy) {

}

