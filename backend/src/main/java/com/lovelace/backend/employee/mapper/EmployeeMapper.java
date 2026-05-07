package com.lovelace.backend.employee.mapper;

import com.lovelace.backend.contract.entity.EmployeeContract;
import com.lovelace.backend.contract.mapper.EmployeeContractMapper;
import com.lovelace.backend.department.entity.Department;
import com.lovelace.backend.employee.dto.request.EmployeeCreateRequest;
import com.lovelace.backend.employee.dto.request.EmployeeUpdateRequest;
import com.lovelace.backend.employee.dto.response.*;
import com.lovelace.backend.employee.entity.Employee;
import com.lovelace.backend.office.entity.Office;
import org.mapstruct.*;

/**
 * Maps Employee entities to use-case specific DTOs and vice versa.
 * Handles transformations for creation, search results, and response representations.
 */
@Mapper(
        componentModel = "spring",
        uses = EmployeeContractMapper.class
)
public interface EmployeeMapper {

    /**
     * Maps an EmployeeCreateRequest DTO to a new Employee entity.
     * System-managed fields such as status and audit metadata are intentionally ignored
     * and set by the service layer or JPA auditing.
     *
     * @param request    the incoming employee creation request
     * @param department the resolved Department entity
     * @param office     the resolved Office entity
     * @return a new Employee entity ready for persistence
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    Employee toNewEntity(final EmployeeCreateRequest request, final Department department, final Office office);

    /**
     * Maps an Employee entity to a lightweight representation used in
     * filtered search results, containing only fields required for table display.
     *
     * @param employee the Employee entity
     * @return the search result representation of the employee
     */
    @Mapping(target = "departmentId", source = "department.id")
    @Mapping(target = "officeId", source = "office.id")
    EmployeeFilterResponse toFilterResponse(final Employee employee);


    /**
     * Maps a newly created Employee entity to an EmployeeCreatedResponse,
     * exposing only the generated identifier and system-assigned status.
     *
     * @param employee the newly created Employee entity
     * @return the creation response DTO
     */
    EmployeeCreatedResponse toCreatedResponse(final Employee employee);

    @Mapping(target = "id", source = "employee.id")
    @Mapping(target = "personalInfo", source = "employee")
    @Mapping(target = "companyInfo", source = "employee")
    @Mapping(target = "contractInfo", source = "contract")
    EmployeeDetailsResponse toDetailsResponse(Employee employee, EmployeeContract contract);

    EmployeePersonalInfoResponse toPersonalInfoResponse(Employee employee);

    @Mapping(target = "departmentId", source = "department.id")
    @Mapping(target = "officeId", source = "office.id")
    EmployeeCompanyInfoResponse toCompanyInfoResponse(Employee employee);

    /**
     * Updates an existing Employee entity with values from an EmployeeUpdateRequest DTO.
     * Only non-null properties from the request will be updated in the entity.
     *
     * @param request the EmployeeUpdateRequest DTO
     * @param entity  the existing Employee entity to be updated
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEmployee(EmployeeUpdateRequest request, @MappingTarget Employee entity);

}
