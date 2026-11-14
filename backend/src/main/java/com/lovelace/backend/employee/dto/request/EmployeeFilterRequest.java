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
    @Size(min = 1, max = 100, message = "Provide between 1 and 100 statuses, or omit the parameter")
    List<@NotNull EmployeeStatus> statuses,

    @Schema(description = "List of positive office IDs to filter by. Nonexistent IDs match no employees and do not cause a 404 response.", example = "[1, 2, 3]")
    @Size(min = 1, max = 100, message = "Provide between 1 and 100 office IDs, or omit the parameter")
    List<@NotNull @Positive Long> officeIds,

    @Schema(description = "List of positive department IDs to filter by. Nonexistent IDs match no employees and do not cause a 404 response.", example = "[1, 2, 3]")
    @Size(min = 1, max = 100, message = "Provide between 1 and 100 department IDs, or omit the parameter")
    List<@NotNull @Positive Long> departmentIds) {

}
