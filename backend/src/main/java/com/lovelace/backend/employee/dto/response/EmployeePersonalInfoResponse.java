package com.lovelace.backend.employee.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Personal information of an employee.")
public record EmployeePersonalInfoResponse(

        @Schema(description = "The first name of the employee", example = "John")
        String firstName,

        @Schema(description = "The last name of the employee", example = "Doe")
        String lastName,

        @Schema(description = "The phone number of the employee", example = "912345678")
        String phone,

        @Schema(description = "The address of the employee", example = "21 Jump Street")
        String address
) {
}
