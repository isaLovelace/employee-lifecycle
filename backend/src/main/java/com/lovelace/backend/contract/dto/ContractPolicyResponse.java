package com.lovelace.backend.contract.dto;

import com.lovelace.backend.contract.enums.ContractType;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Data Transfer Object for Contract Policy response")
public record ContractPolicyResponse(

        @Schema(description = "The Id of the contract policy", example = "1")
        Long id,

        @Schema(description = "The label of the contract policy", example = "fixed-term-6months")
        String label,

        @Schema(description = "The contract type associated with the policy", example = "FIXED_TERM")
        ContractType contractType,

        @Schema(description = "The duration in months of the contract policy", example = "6")
        Integer durationMonths,

        @Schema(description = "The termination notice period in days", example = "30")
        Integer noticePeriodDays
) {}
