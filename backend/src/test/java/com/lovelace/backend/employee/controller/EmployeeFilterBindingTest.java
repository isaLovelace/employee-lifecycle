package com.lovelace.backend.employee.controller;

import com.lovelace.backend.employee.dto.request.EmployeeFilterRequest;
import com.lovelace.backend.employee.enums.EmployeeStatus;
import com.lovelace.backend.employee.service.EmployeeService;
import com.lovelace.backend.shared.exception.GlobalExceptionHandler;
import com.lovelace.backend.shared.validation.QueryParameterValidator;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class EmployeeFilterBindingTest {
    private EmployeeService service;
    private MockMvc mvc;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {
        service = mock(EmployeeService.class);
        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mvc = MockMvcBuilders.standaloneSetup(new EmployeeController(service, new QueryParameterValidator()))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @AfterEach
    void closeValidator() {
        validator.close();
    }

    @ParameterizedTest
    @ValueSource(strings = {"officeId", "departmentId", "status", "OfficeIds"})
    void unknownQueryParameterIsRejected(String parameter) throws Exception {
        mvc.perform(get("/api/v1/employees")
                        .queryParam(parameter, "1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("INVALID_REQUEST"))
                .andExpect(jsonPath("$.details." + parameter).value("Unknown query parameter"));

        verifyNoInteractions(service);
    }

    @Test
    void allUnknownParametersAreReportedAlongsideValidFilters() throws Exception {
        mvc.perform(get("/api/v1/employees")
                        .queryParam("statuses", "ACTIVE")
                        .queryParam("officeId", "1", "2")
                        .queryParam("departamentIds", "3"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("INVALID_REQUEST"))
                .andExpect(jsonPath("$.details.officeId").value("Unknown query parameter"))
                .andExpect(jsonPath("$.details.departamentIds").value("Unknown query parameter"))
                .andExpect(jsonPath("$.details.statuses").doesNotExist());

        verifyNoInteractions(service);
    }

    @ParameterizedTest
    @ValueSource(strings = {"officeIds", "departmentIds", "statuses"})
    void explicitlyEmptyParameterIsRejected(String parameter) throws Exception {
        mvc.perform(get("/api/v1/employees").queryParam(parameter, ""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("INVALID_REQUEST"))
                .andExpect(jsonPath("$.details." + parameter).isString());
        verifyNoInteractions(service);
    }

    @ParameterizedTest
    @ValueSource(strings = {"officeIds", "departmentIds", "statuses"})
    void whitespaceParameterIsRejected(String parameter) throws Exception {
        mvc.perform(get("/api/v1/employees").queryParam(parameter, "   "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("INVALID_REQUEST"));
        verifyNoInteractions(service);
    }

    @Test
    void allEmptyParametersReturnAllThreeErrors() throws Exception {
        mvc.perform(get("/api/v1/employees")
                        .queryParam("officeIds", "")
                        .queryParam("departmentIds", "")
                        .queryParam("statuses", ""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("INVALID_REQUEST"))
                .andExpect(jsonPath("$.details.officeIds").isString())
                .andExpect(jsonPath("$.details.departmentIds").isString())
                .andExpect(jsonPath("$.details.statuses").isString());
        verifyNoInteractions(service);
    }

    static Stream<Arguments> filtersWithEmptyOrWhitespaceElements() {
        return Stream.of("officeIds", "departmentIds", "statuses")
                .flatMap(parameter -> Stream.of("", "   ")
                        .map(element -> Arguments.of(parameter, element)));
    }

    @ParameterizedTest
    @MethodSource("filtersWithEmptyOrWhitespaceElements")
    void repeatedParameterWithAtLeastOneEmptyOrWhitespaceElementIsRejected(
            String parameter, String element) throws Exception {
        String valid = parameter.equals("statuses") ? "ACTIVE" : "1";
        mvc.perform(get("/api/v1/employees").queryParam(parameter, valid, element))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("INVALID_REQUEST"));
        verifyNoInteractions(service);
    }

    @Test
    void omittedParametersReachServiceAsNull() throws Exception {
        mvc.perform(get("/api/v1/employees"))
                .andExpect(status().isOk());
        verify(service).searchEmployeesByFilter(new EmployeeFilterRequest(null, null, null));
    }

    @Test
    void validRepeatedParametersBindToTypedLists() throws Exception {
        mvc.perform(get("/api/v1/employees")
                        .queryParam("statuses", "ACTIVE", "ONBOARDING")
                        .queryParam("officeIds", "1", "2")
                        .queryParam("departmentIds", "3", "4"))
                .andExpect(status().isOk());
        verify(service).searchEmployeesByFilter(new EmployeeFilterRequest(
                List.of(EmployeeStatus.ACTIVE, EmployeeStatus.ONBOARDING),
                List.of(1L, 2L), List.of(3L, 4L)));
    }

    @Test
    void validCommaSeparatedParametersBindToTypedLists() throws Exception {
        mvc.perform(get("/api/v1/employees")
                        .queryParam("statuses", "ACTIVE,ONBOARDING")
                        .queryParam("officeIds", "1,2")
                        .queryParam("departmentIds", "3,4"))
                .andExpect(status().isOk());

        verify(service).searchEmployeesByFilter(new EmployeeFilterRequest(
                List.of(EmployeeStatus.ACTIVE, EmployeeStatus.ONBOARDING),
                List.of(1L, 2L),
                List.of(3L, 4L)));
    }
}
