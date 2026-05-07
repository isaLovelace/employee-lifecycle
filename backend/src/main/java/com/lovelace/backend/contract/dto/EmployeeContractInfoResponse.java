package com.lovelace.backend.contract.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Current contract information of an employee.")
public record EmployeeContractInfoResponse(
        @Schema(description = "The ID of the employee contract", example = "10")
        Long id,

        @Schema(description = "The ID of the contract policy associated with the contract", example = "4")
        Long contractPolicyId,

        @Schema(description = "The contract start date", example = "2026-05-05")
        LocalDate startDate,

        @Schema(description = "The contract end date", example = "2026-11-05")
        LocalDate endDate,

        @Schema(description = "The notice period in days copied from the contract policy at contract creation time", example = "30")
        Integer noticePeriodDays,

        @Schema(description = "Indicates whether this is the employee's current contract", example = "true")
        boolean current,

        @Schema(description = "Indicates whether termination has been scheduled for this contract", example = "false")
        boolean scheduledTermination
) {}
