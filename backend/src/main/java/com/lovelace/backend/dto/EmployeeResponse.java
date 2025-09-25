package com.lovelace.backend.dto;

import com.lovelace.backend.enums.EmployeeStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeResponseDTO {

    private Long id;
    private String firstName;
    private String lastName;
    private String emailId;
    private EmployeeStatus status;
    private LocalDateTime statusChangeAt;
    private DepartmentResponse department;
    private OfficeResponse office;
}
