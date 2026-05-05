package com.lovelace.backend.contract.entity;

import com.lovelace.backend.contract.enums.ContractType;
import com.lovelace.backend.employee.entity.Employee;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Entity class representing the contract per employee
 */
@Entity
@Table(name = "employee_contracts")
@EntityListeners(AuditingEntityListener.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EmployeeContract {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contract_policy_id", nullable = false)
    private ContractPolicy contractPolicy;

    @Column(nullable = false)
    private LocalDate startDate;

    private LocalDate endDate;

    private Integer noticePeriodDays;

    private boolean current;

    @Column(nullable = false)
    private boolean scheduledTermination = false;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private Instant updatedAt;

    @CreatedBy
    @Column(nullable = false, updatable = false, length = 100)
    private String createdBy;

    @LastModifiedBy
    @Column(nullable = false, length = 100)
    private String updatedBy;

    public static EmployeeContract createCurrent(
            Employee employee,
            ContractPolicy policy,
            LocalDate startDate
    ) {
        EmployeeContract contract = new EmployeeContract();
        contract.employee = employee;
        contract.contractPolicy = policy;
        contract.startDate = startDate;
        contract.endDate = calculateEndDate(startDate, policy);
        contract.noticePeriodDays = policy.getNoticePeriodDays();
        contract.current = true;
        return contract;
    }

    private static LocalDate calculateEndDate(LocalDate startDate, ContractPolicy policy) {
        if (policy.getContractType() == ContractType.PERMANENT) {
            return null;
        }
        return startDate.plusMonths(policy.getDurationMonths());
    }


}
