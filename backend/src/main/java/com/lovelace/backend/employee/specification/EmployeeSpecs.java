package com.lovelace.backend.employee.specification;

import com.lovelace.backend.employee.entity.Employee;
import com.lovelace.backend.employee.enums.EmployeeStatus;
import java.util.Collection;
import org.springframework.data.jpa.domain.Specification;

/**
 * Specifications for querying Employee entities based on various criteria.
 */
public final class EmployeeSpecs {

  private EmployeeSpecs() {
  }

  /**
   * Specification to filter employees by their statuses.
   *
   * @param statuses a collection of EmployeeStatus to filter by
   * @return a Specification for filtering employees by the given statuses
   */
  public static Specification<Employee> hasStatuses(Collection<EmployeeStatus> statuses) {
    return (root, query, criteriaBuilder) ->
        root.get("status").in(statuses);
  }

  /**
   * Specification to filter employees by their department IDs.
   *
   * @param departmentIds a collection of department IDs to filter by
   * @return a Specification for filtering employees by the given department IDs
   */
  public static Specification<Employee> hasDepartments(Collection<Long> departmentIds) {
    return (root, query, criteriaBuilder) ->
        root.get("department").get("id").in(departmentIds);
  }

  /**
   * Specification to filter employees by their office IDs.
   *
   * @param officeIds a collection of office IDs to filter by
   * @return a Specification for filtering employees by the given office IDs
   */
  public static Specification<Employee> hasOffices(Collection<Long> officeIds) {
    return (root, query, criteriaBuilder) ->
        root.get("office").get("id").in(officeIds);
  }

}


