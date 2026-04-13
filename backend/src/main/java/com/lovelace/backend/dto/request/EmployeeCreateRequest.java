package com.lovelace.backend.dto.request;

import com.lovelace.backend.validation.StringNormalizer;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Data Transfer Object for creating a new Employee.")
public record EmployeeCreateRequest(

        @Schema(description = "The first name of the employee", example = "John")
        @NotBlank(message = "First name is required")
        @Size(max = 100)
        String firstName,

        @Schema(description = "The last name of the employee", example = "Doe")
        @NotBlank(message = "Last name is required")
        @Size(max = 100)
        String lastName,

        @Schema(description = "The phone number of the employee", example = "1234567890")
        @NotBlank(message = "Phone is required")
        @Size(min = 8, max = 20)
        @Pattern(regexp = "^[+]?\\d+$", message = "Phone must contain only digits and optional +")
        String phone,

        @Schema(description = "The address of the employee", example = "123 Main St, Cityville")
        @NotBlank(message = "Address is required")
        @Size(max = 100)
        String address,

        @Schema(description = "The ID of the department the employee belongs to", example = "1")
        @NotNull(message = "Department must be attributed to the employee")
        Long departmentId,

        @Schema(description = "The ID of the office where the employee is located", example = "1")
        @NotNull(message = "Office must be attributed to the employee")
        Long officeId
) {
    public EmployeeCreateRequest {
        firstName = StringNormalizer.normalize(firstName);
        lastName = StringNormalizer.normalize(lastName);
        phone = StringNormalizer.normalize(phone);
        address = StringNormalizer.normalize(address);
    }
}
