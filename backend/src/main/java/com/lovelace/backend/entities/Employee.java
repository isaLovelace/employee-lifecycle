package com.lovelace.backend.entities;

import com.lovelace.backend.enums.EmployeeStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name="employees")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Employee {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name="first_name", nullable = false)
	private String firstName;

	@Column(name="last_name", nullable = false)
	private String lastName;

	@Column(name="email_id", nullable = false, unique = true)
	private String emailId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private EmployeeStatus status = EmployeeStatus.ACTIVE;

	@Column
	private LocalDateTime statusChangeAt;

	@ManyToOne(fetch = FetchType.LAZY,  optional = false)
	@JoinColumn(name = "department_id", nullable = false)
	private Department department;

	@ManyToOne(fetch = FetchType.LAZY,  optional = false)
	@JoinColumn(name = "office_id", nullable = false)
	private Office office;
}
