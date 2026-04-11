package com.lovelace.backend.entity;

import com.lovelace.backend.enums.EmployeeStatus;
import com.lovelace.backend.enums.StatusReasonCode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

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
    @Column(name = "status", nullable = false)
    private EmployeeStatus status;

    @CreatedDate
    @Column(name = "changed_at", nullable = false, updatable = false)
    private LocalDateTime changedAt;

    @CreatedBy
    @Column(name = "changed_by", updatable = false, length = 100)
    private String changedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "reason_code", nullable = false)
    private StatusReasonCode reasonCode;

    @Column(name = "reason_details", length = 1000)
    private String reasonDetails;
}