package com.lovelace.backend.controller;

import com.lovelace.backend.dto.request.EmployeeCreateRequest;
import com.lovelace.backend.dto.request.EmployeeFilterRequest;
import com.lovelace.backend.dto.response.EmployeeResponse;
import com.lovelace.backend.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
public class EmployeeController {

  private final EmployeeService service;

  @GetMapping
  public List<EmployeeResponse> getFilteredEmployees(
      @ModelAttribute EmployeeFilterRequest employeeFilterRequest) {
    return service.searchEmployeesByFilter(employeeFilterRequest);
  }

  @PostMapping
  public EmployeeResponse createEmployee(
      @RequestBody EmployeeCreateRequest employeeCreateRequest) {
    return service.createEmployee(employeeCreateRequest);
  }

  @PatchMapping("/{id}")
  public EmployeeResponse updateEmployee(@PathVariable Long id,
      @RequestBody EmployeeCreateRequest employeeCreateRequest) {
    return service.updateEmployee(id, employeeCreateRequest);
  }

  @DeleteMapping("/{id}")
  public void deleteEmployee(@PathVariable Long id) {
    service.softDeleteEmployee(id);
  }
}
