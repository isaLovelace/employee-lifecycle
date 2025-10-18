package com.lovelace.backend.dto.request;

import com.lovelace.backend.enums.EmployeeStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Data Transfer Object for filtering employees based on various criteria.
 *
 * @param statuses      list of employee statuses to filter by
 * @param officeIds     list of office IDs to filter by
 * @param departmentIds list of department IDs to filter by
 */
public record EmployeeFilterRequest(
    @Size(max = 100, message = "Maximum 100 statuses allowed")
    List <@NotNull EmployeeStatus> statuses,

    @Size(max = 100, message = "Maximum 100 office IDs allowed")
    List<@NotNull @Positive Long> officeIds,

    @Size(max = 100, message = "Maximum 100 department IDs allowed")
    List<@NotNull @Positive Long> departmentIds) {

}
