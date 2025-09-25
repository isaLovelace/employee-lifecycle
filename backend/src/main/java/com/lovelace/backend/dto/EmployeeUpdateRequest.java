package com.lovelace.backend.dto;

import com.lovelace.backend.enums.EmployeeStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeUpdateRequest {

    private String firstName;
    private String lastName;
    private String emailId;
    private EmployeeStatus status;
    private Long departmentId;
    private Long officeId;
}
