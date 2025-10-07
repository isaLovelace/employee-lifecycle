package com.lovelace.backend.dto.request;

import com.lovelace.backend.enums.EmployeeStatus;
import java.util.List;

public record EmployeeFilterRequest(List<EmployeeStatus> statuses, List<Long> officeIds,
                                    List<Long> departmentIds) {

}
