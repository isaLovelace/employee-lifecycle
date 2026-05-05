package com.lovelace.backend.contract.controller;

import com.lovelace.backend.contract.dto.ContractPolicyResponse;
import com.lovelace.backend.contract.service.ContractPolicyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/contract-policies")
@RequiredArgsConstructor
@Tag(
        name = "Contract policies",
        description = "Provides predefined contract policy configurations used when creating employees"
)
public class ContractPolicyController {

    private final ContractPolicyService service;

    @Operation(summary = "Get all contract policies")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved list of contract policies")
    @GetMapping
    public ResponseEntity<List<ContractPolicyResponse>> getAllContractPolicies() {
        return ResponseEntity.ok(service.getAllContractPolicies());
    }
}
