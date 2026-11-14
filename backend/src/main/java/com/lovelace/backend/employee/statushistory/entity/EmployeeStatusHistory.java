package com.lovelace.backend.employee.statushistory.entity;

import com.lovelace.backend.employee.entity.Employee;
import com.lovelace.backend.employee.enums.EmployeeStatus;
import com.lovelace.backend.employee.statushistory.enums.StatusReasonCode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

/**
 * Entity class representing the history of status changes for an Employee.
 */
@Entity
@Table(name = "employee_status_history")
@EntityListeners(AuditingEntityListener.class)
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

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant changedAt;

    @CreatedBy
    @Column(updatable = false, length = 100)
    private String changedBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusReasonCode reasonCode;

    @Column(length = 1000)
    private String reasonDetails;

    public static EmployeeStatusHistory create(
            Employee employee,
            EmployeeStatus status,
            StatusReasonCode reasonCode
    ) {
        EmployeeStatusHistory history = new EmployeeStatusHistory();
        history.employee = employee;
        history.status = status;
        history.reasonCode = reasonCode;
        return history;
    }
}