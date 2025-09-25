package com.lovelace.backend.utils;

import com.lovelace.backend.entities.Employee;
import com.lovelace.backend.enums.EmployeeStatus;
import org.springframework.data.jpa.domain.Specification;

public final class EmployeeSpecs {

  private EmployeeSpecs() {
  }

  public static Specification<Employee> hasStatus(EmployeeStatus status) {
    return (root, query, criteriaBuilder) -> criteriaBuilder.equal(
        root.get("status"), status);
  }

  public static Specification<Employee> hasDepartment(Long departmentId) {
    return (root, query, criteriaBuilder) -> criteriaBuilder.equal(
        root.get("department").get("id"), departmentId);
  }

  public static Specification<Employee> hasOffice(Long officeId) {
    return (root, query, criteriaBuilder) -> criteriaBuilder.equal(
        root.get("office").get("id"), officeId);
  }

}


