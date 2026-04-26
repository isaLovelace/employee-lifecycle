package com.lovelace.backend.employee.dto.request;

import com.lovelace.backend.employee.enums.EmployeeStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

@Schema(description = "Data Transfer Object for filtering Employees based on status, office IDs, and department IDs.")
public record EmployeeFilterRequest(
    @Schema(description = "List of employee statuses to filter by", example = "[\"ACTIVE\", \"INACTIVE\", \"TERMINATED\"]")
    @Size(max = 100, message = "Maximum 100 statuses allowed")
    List<@NotNull EmployeeStatus> statuses,

    @Schema(description = "List of office IDs to filter by", example = "[1, 2, 3]")
    @Size(max = 100, message = "Maximum 100 office IDs allowed")
    List<@NotNull @Positive Long> officeIds,

    @Schema(description = "List of department IDs to filter by", example = "[1, 2, 3]")
    @Size(max = 100, message = "Maximum 100 department IDs allowed")
    List<@NotNull @Positive Long> departmentIds) {

}
