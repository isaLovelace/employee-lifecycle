package com.lovelace.backend.department.controller;

import com.lovelace.backend.department.dto.DepartmentResponse;
import com.lovelace.backend.department.service.DepartmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/departments")
@RequiredArgsConstructor
@Tag(name = "Department management", description = "Operations for managing departments")
public class DepartmentController {

  private final DepartmentService service;

  @Operation(summary = "Get all departments")
  @ApiResponse(responseCode = "200", description = "Successfully retrieved list of departments")
  @GetMapping
  public ResponseEntity<List<DepartmentResponse>> getAllDepartments() {
    return ResponseEntity.ok(service.getAllDepartments());
  }
}
