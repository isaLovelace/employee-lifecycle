package com.lovelace.backend.entity;

import com.lovelace.backend.enums.EmployeeStatus;
import com.lovelace.backend.enums.StatusReasonCode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Entity class representing the history of status changes for an Employee.
 */
@Entity
@Table(name = "employee_status_history")
@Getter
@Setter
@NoArgsConstructor
public class EmployeeStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EmployeeStatus status;

    @Column(nullable = false, updatable = false)
    private Instant changedAt;

    @Column(updatable = false, length = 100)
    private String changedBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusReasonCode reasonCode;

    @Column(length = 1000)
    private String reasonDetails;
}