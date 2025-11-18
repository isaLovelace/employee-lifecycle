package com.lovelace.backend.controller;

import com.lovelace.backend.dto.request.EmployeeCreateRequest;
import com.lovelace.backend.dto.request.EmployeeFilterRequest;
import com.lovelace.backend.dto.request.EmployeeUpdateRequest;
import com.lovelace.backend.dto.response.EmployeeResponse;
import com.lovelace.backend.dto.response.ErrorResponse;
import com.lovelace.backend.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
@Tag(name = "Employee management", description = "Operations for managing employees")
public class EmployeeController {

  private final EmployeeService service;

  @Operation(
      summary = "Get employees by filter criteria",
      description = "Filters are optional. Each filter list can contain up to 100 items.")
  @ApiResponse(responseCode = "200", description = "Successfully retrieved list of employees matching the filter criteria")
  @ApiResponse(
      responseCode = "400",
      description = "Invalid filter criteria provided",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class))
  )
  @GetMapping
  public ResponseEntity<List<EmployeeResponse>> getFilteredEmployees(
      @Valid @ModelAttribute EmployeeFilterRequest employeeFilterRequest) {
    return ResponseEntity.ok(service.searchEmployeesByFilter(employeeFilterRequest));
  }

  @Operation(summary = "Create a new employee")
  @ApiResponse(responseCode = "200", description = "Successfully created a new employee")
  @ApiResponse(
      responseCode = "400",
      description = "Invalid employee data provided",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class))
  )
  @ApiResponse(
      responseCode = "404",
      description = "Department/Office not found",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class))
  )
  @ApiResponse(
      responseCode = "409",
      description = "Email already in use",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class))
  )
  @PostMapping
  public EmployeeResponse createEmployee(
      @Valid @RequestBody EmployeeCreateRequest employeeCreateRequest) {
    return service.createEmployee(employeeCreateRequest);
  }

  @Operation(summary = "Update an existing employee")
  @ApiResponse(responseCode = "200", description = "Successfully updated the employee")
  @ApiResponse(
      responseCode = "400",
      description = "Invalid employee data provided",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class))
  )
  @ApiResponse(
      responseCode = "404",
      description = "Employee/Department/Office not found",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class))
  )
  @PatchMapping("/{id}")
  public EmployeeResponse updateEmployee(@PathVariable Long id,
      @Valid @RequestBody EmployeeUpdateRequest employeeUpdateRequest) {
    return service.updateEmployee(id, employeeUpdateRequest);
  }

  @Operation(summary = "Soft delete an employee")
  @ApiResponse(responseCode = "200", description = "Successfully soft deleted the employee")
  @ApiResponse(
      responseCode = "404",
      description = "Employee not found",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class))
  )
  @DeleteMapping("/{id}")
  public void deleteEmployee(@PathVariable Long id) {
    service.softDeleteEmployee(id);
  }
}
