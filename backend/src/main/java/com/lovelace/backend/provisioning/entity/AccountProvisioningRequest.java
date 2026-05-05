package com.lovelace.backend.provisioning.entity;

import com.lovelace.backend.employee.entity.Employee;
import com.lovelace.backend.provisioning.enums.ProvisioningStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

/**
 * Entity class representing the requests responsible for preparing a company account for a newly created employee.
 * This entity tracks the lifecycle of the provisioning process,
 * including its current status, processing attempts, and any errors
 * that occur during execution.
 */
@Entity
@Table(name = "account_provisioning_requests")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
public class AccountProvisioningRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false, unique = true)
    private Employee employee;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProvisioningStatus status;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    private Instant processedAt;

    @Column(length = 1000)
    private String errorMessage;

    @Column(nullable = false)
    private int retryCount;

    public static AccountProvisioningRequest pendingFor(Employee employee) {
        AccountProvisioningRequest request = new AccountProvisioningRequest();
        request.employee = employee;
        request.status = ProvisioningStatus.PENDING;
        request.retryCount = 0;
        return request;
    }
}
