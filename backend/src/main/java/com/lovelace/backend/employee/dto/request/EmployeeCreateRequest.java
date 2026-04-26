package com.lovelace.backend.employee.dto.request;

import com.lovelace.backend.shared.util.StringNormalizer;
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
        @Pattern(regexp = NAME_REGEX,
                message = "Name must contain only letters and may include spaces, hyphens, or apostrophes")
        String firstName,

        @Schema(description = "The last name of the employee", example = "Doe")
        @NotBlank(message = "Last name is required")
        @Size(max = 100)
        @Pattern(regexp = NAME_REGEX,
                message = "Name must contain only letters and may include spaces, hyphens, or apostrophes")
        String lastName,

        @Schema(description = "The phone number of the employee", example = "1234567890")
        @NotBlank(message = "Phone is required")
        @Size(min = 8, max = 20)
        @Pattern(regexp = PHONE_REGEX, message = "Phone must contain only digits and optional +")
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
    private static final String PHONE_REGEX = "^[+]?\\d+$";
    private static final String NAME_REGEX = "^\\s*\\p{L}+([ '\\-]\\p{L}+)*\\s*$";

    public EmployeeCreateRequest {
        firstName = StringNormalizer.normalizeInput(firstName);
        lastName = StringNormalizer.normalizeInput(lastName);
        phone = StringNormalizer.normalizeInput(phone);
        address = StringNormalizer.normalizeInput(address);
    }
}
