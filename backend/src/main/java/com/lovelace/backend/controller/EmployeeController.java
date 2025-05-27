package com.lovelace.backend.controller;

import com.lovelace.backend.dto.EmployeeRequestDTO;
import com.lovelace.backend.dto.EmployeeResponseDTO;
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
	public List<EmployeeResponseDTO> getAllActiveEmployees() {
		return service.getAllActiveEmployees();
	}

	@GetMapping("/inactive")
	public List<EmployeeResponseDTO> getAllInactiveEmployees() {
		return service.getAllInactiveEmployees();
	}

	@PostMapping
	public EmployeeResponseDTO createEmployee(@RequestBody EmployeeRequestDTO employeeRequestDTO) {
		return service.createEmployee(employeeRequestDTO);
	}

	@PutMapping("/{id}")
	public EmployeeResponseDTO updateEmployee(@PathVariable Long id,
											  @RequestBody EmployeeRequestDTO employeeRequestDTO) {
		return service.updateEmployee(id,employeeRequestDTO);
	}

	@DeleteMapping("/{id}")
	public void deleteEmployee(@PathVariable Long id) {
		service.softDeleteEmployee(id);
	}
}
