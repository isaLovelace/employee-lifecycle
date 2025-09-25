package com.lovelace.backend.controller;

import com.lovelace.backend.dto.EmployeeCreateRequest;
import com.lovelace.backend.dto.EmployeeResponse;
import com.lovelace.backend.enums.EmployeeStatus;
import com.lovelace.backend.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
public class EmployeeController {

	private final EmployeeService service;

	@GetMapping
	public List<EmployeeResponse> getFilteredEmployees(@RequestParam(required = false) EmployeeStatus status,
														  @RequestParam(required = false) Long officeId,
														  @RequestParam(required = false) Long departmentId) {


		return service.searchEmployees(status,officeId,departmentId);
	}


	@PostMapping
	public EmployeeResponse createEmployee(@RequestBody EmployeeCreateRequest employeeCreateRequest) {
		return service.createEmployee(employeeCreateRequest);
	}

	@PutMapping("/{id}")
	public EmployeeResponse updateEmployee(@PathVariable Long id,
											  @RequestBody EmployeeCreateRequest employeeCreateRequest) {
		return service.updateEmployee(id, employeeCreateRequest);
	}

	@DeleteMapping("/{id}")
	public void deleteEmployee(@PathVariable Long id) {
		service.softDeleteEmployee(id);
	}
}
