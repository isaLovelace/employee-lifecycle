package com.lovelace.backend.employee.controller;

import com.lovelace.backend.employee.dto.request.EmployeeCreateRequest;
import com.lovelace.backend.employee.dto.request.EmployeeFilterRequest;
import com.lovelace.backend.employee.dto.request.EmployeeUpdateRequest;
import com.lovelace.backend.employee.dto.response.EmployeeCreatedResponse;
import com.lovelace.backend.employee.dto.response.EmployeeDetailsResponse;
import com.lovelace.backend.employee.dto.response.EmployeeFilterResponse;
import com.lovelace.backend.shared.error.ErrorResponse;
import com.lovelace.backend.shared.validation.QueryParameterValidator;
import com.lovelace.backend.employee.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;

import java.net.URI;
import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
@Tag(name = "Employee management", description = "Operations for managing employees")
public class EmployeeController {


    private static final Set<String> SEARCH_QUERY_PARAMETERS =
            Arrays.stream(EmployeeFilterRequest.class.getRecordComponents())
                    .map(RecordComponent::getName)
                    .collect(Collectors.toUnmodifiableSet());

    private final EmployeeService service;
    private final QueryParameterValidator queryParameterValidator;

    @Operation(
            summary = "Get employees by filter criteria",
            description = """
                    Filters are optional. When provided, each filter list must contain between 1 and 100 items.
                    Blank filter parameters are rejected. Values within a filter are combined with OR;
                    different filters are combined with AND.

                    Only statuses, officeIds and departmentIds are accepted as query parameter names.
                    Names are case-sensitive. Unknown names (for example, officeId) return HTTP 400
                    with INVALID_REQUEST and an error for each unknown parameter in details.

                    All three filters accept repeated query parameters or a single comma-separated value.
                    For example, statuses=ACTIVE&statuses=ONBOARDING is equivalent to statuses=ACTIVE,ONBOARDING.
                    Likewise, officeIds=1&officeIds=2 is equivalent to officeIds=1,2, and
                    departmentIds=3&departmentIds=4 is equivalent to departmentIds=3,4.

                    Office and department IDs do not need to exist to be valid search criteria.
                    IDs that do not exist simply match no employees.
                    If no employees match the supplied filters, the endpoint returns HTTP 200
                    with an empty array ([])
                    """)
    @ApiResponse(responseCode = "200", description = "Matching employees, or an empty array ([]) when no employees match")
    @ApiResponse(
            responseCode = "400",
            description = "Invalid filter criteria provided",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @GetMapping
    public List<EmployeeFilterResponse> getFilteredEmployees(
            @Valid @ModelAttribute @ParameterObject EmployeeFilterRequest employeeFilterRequest,
            HttpServletRequest request) {

        queryParameterValidator.validate(request, SEARCH_QUERY_PARAMETERS);
        return service.searchEmployeesByFilter(employeeFilterRequest);
    }

    @Operation(summary = "Create a new employee",
            description = """
                    Creates a new employee in ONBOARDING status,registers the status history, the initial contract, 
                    provisioning request,and returns the created resource location.
                    """)
    @ApiResponse(responseCode = "201", description = "Successfully created a new employee")
    @ApiResponse(
            responseCode = "400",
            description = "Invalid employee data provided",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Department/Office/Contract Policy not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @PostMapping
    public ResponseEntity<EmployeeCreatedResponse> createEmployee(
            @Valid @RequestBody EmployeeCreateRequest request) {

        final EmployeeCreatedResponse response = service.createEmployee(request);
        final URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity
                .created(location)
                .body(response);
    }

    @GetMapping("/{id}")
    public EmployeeDetailsResponse getEmployeeDetails(@PathVariable Long id) {
        return service.getEmployeeDetails(id);
    }



    @Operation(summary = "Update an existing employee")
    @ApiResponse(responseCode = "200", description = "Successfully updated the employee")
    @ApiResponse(
            responseCode = "400",
            description = "Invalid employee data provided",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Employee/Department/Office not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @PatchMapping("/{id}")
    public EmployeeFilterResponse updateEmployee(@PathVariable Long id,
                                                 @Valid @RequestBody EmployeeUpdateRequest employeeUpdateRequest) {
        return service.updateEmployee(id, employeeUpdateRequest);
    }

    @Operation(summary = "Soft delete an employee")
    @ApiResponse(responseCode = "200", description = "Successfully soft deleted the employee")
    @ApiResponse(
            responseCode = "404",
            description = "Employee not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @DeleteMapping("/{id}")
    public void deleteEmployee(@PathVariable Long id) {
        service.softDeleteEmployee(id);
    }
}
