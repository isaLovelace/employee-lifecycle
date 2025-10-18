package com.lovelace.backend.specification;

import com.lovelace.backend.entity.Employee;
import com.lovelace.backend.enums.EmployeeStatus;
import java.util.Collection;
import org.springframework.data.jpa.domain.Specification;

public final class EmployeeSpecs {

  private EmployeeSpecs() {
  }

  public static Specification<Employee> hasStatuses(Collection<EmployeeStatus> statuses) {
    return (root, query, criteriaBuilder) ->
        root.get("status").in(statuses);
  }

  public static Specification<Employee> hasDepartments(Collection<Long> departmentIds) {
    return (root, query, criteriaBuilder) ->
        root.get("department").get("id").in(departmentIds);
  }

  public static Specification<Employee> hasOffices(Collection<Long> officeIds) {
    return (root, query, criteriaBuilder) ->
        root.get("office").get("id").in(officeIds);
  }

}


