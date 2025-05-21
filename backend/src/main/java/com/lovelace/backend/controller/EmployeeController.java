package com.lovelace.backend.controller;

import com.lovelace.backend.model.Employee;
import com.lovelace.backend.repository.EmployeeRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/")
//@RequiredArgsConstructor --> is not injecting what is happen?
public class EmployeeController {

	private final EmployeeRepository employeeRepository;
	public EmployeeController(EmployeeRepository employeeRepository) {
		this.employeeRepository = employeeRepository;
	}

	@GetMapping("employees")
	public List<Employee> getAllEmployees() {
		return employeeRepository.findAll();
	}
}
