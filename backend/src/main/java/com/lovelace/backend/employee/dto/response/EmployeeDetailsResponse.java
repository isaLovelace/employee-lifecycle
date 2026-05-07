package com.lovelace.backend.employee.dto.response;

import com.lovelace.backend.contract.dto.EmployeeContractInfoResponse;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Detailed representation of an employee used in the employee details view.")
public record EmployeeDetailsResponse(
        @Schema(description = "The ID of the employee", example = "1")
        Long id,

        @Schema(description = "Personal information of the employee")
        EmployeePersonalInfoResponse personalInfo,

        @Schema(description = "Company-related information of the employee")
        EmployeeCompanyInfoResponse companyInfo,

        @Schema(description = "Current contract information of the employee")
        EmployeeContractInfoResponse contractInfo
) {}
