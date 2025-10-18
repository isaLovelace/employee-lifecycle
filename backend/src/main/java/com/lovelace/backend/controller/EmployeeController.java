package com.lovelace.backend.controller;

import com.lovelace.backend.dto.request.EmployeeCreateRequest;
import com.lovelace.backend.dto.request.EmployeeFilterRequest;
import com.lovelace.backend.dto.request.EmployeeUpdateRequest;
import com.lovelace.backend.dto.response.EmployeeResponse;
import com.lovelace.backend.service.EmployeeService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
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
public class EmployeeController {

  private final EmployeeService service;

  @GetMapping
  public List<EmployeeResponse> getFilteredEmployees(
     @Valid @ModelAttribute EmployeeFilterRequest employeeFilterRequest) {
    return service.searchEmployeesByFilter(employeeFilterRequest);
  }

  @PostMapping
  public EmployeeResponse createEmployee(
      @Valid @RequestBody EmployeeCreateRequest employeeCreateRequest) {
    return service.createEmployee(employeeCreateRequest);
  }

  @PatchMapping ("/{id}")
  public EmployeeResponse updateEmployee(@PathVariable Long id,
     @Valid @RequestBody EmployeeUpdateRequest employeeUpdateRequest) {
    return service.updateEmployee(id, employeeUpdateRequest);
  }

  @DeleteMapping("/{id}")
  public void deleteEmployee(@PathVariable Long id) {
    service.softDeleteEmployee(id);
  }
}
