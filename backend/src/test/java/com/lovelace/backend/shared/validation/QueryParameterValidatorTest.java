package com.lovelace.backend.shared.validation;

import com.lovelace.backend.shared.error.ErrorCode;
import com.lovelace.backend.shared.exception.UnknownQueryParametersException;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QueryParameterValidatorTest {

    private final QueryParameterValidator validator = new QueryParameterValidator();

    @Test
    void requestWithoutParametersIsAccepted() {
        MockHttpServletRequest request = new MockHttpServletRequest();

        assertThatCode(() -> validator.validate(request, Set.of("officeIds")))
                .doesNotThrowAnyException();
    }

    @Test
    void allowedRepeatedParameterIsAccepted() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addParameter("officeIds", "1", "2");

        assertThatCode(() -> validator.validate(request, Set.of("officeIds")))
                .doesNotThrowAnyException();
    }

    @Test
    void allUnknownNamesAreReportedWithoutIncludingAllowedNames() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addParameter("statuses", "ACTIVE");
        request.addParameter("officeId", "1", "2");
        request.addParameter("departmentId", "3");

        UnknownQueryParametersException exception = assertThrows(UnknownQueryParametersException.class,
                () -> validator.validate(request, Set.of("statuses", "officeIds", "departmentIds")));

        assertThat(exception).isNotNull();
        assertThat(exception.getParameterNames()).containsExactlyInAnyOrder("officeId", "departmentId");
        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.INVALID_REQUEST);
        assertThat(exception.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void parameterNamesAreCaseSensitive() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addParameter("OfficeIds", "1");

        UnknownQueryParametersException exception = assertThrows(UnknownQueryParametersException.class,
                () -> validator.validate(request, Set.of("officeIds")));

        assertThat(exception).isNotNull();
        assertThat(exception.getParameterNames()).containsExactly("OfficeIds");
    }

    @Test
    void allowedNamesAreDefinedByTheCallingEndpoint() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addParameter("page", "0");

        assertThatCode(() -> validator.validate(request, Set.of("page")))
                .doesNotThrowAnyException();

        UnknownQueryParametersException exception = assertThrows(UnknownQueryParametersException.class,
                () -> validator.validate(request, Set.of("officeIds")));

        assertThat(exception).isNotNull();
        assertThat(exception.getParameterNames()).containsExactly("page");
    }

    @Test
    void valueValidationIsLeftToTheRequestDto() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addParameter("officeIds", "", "invalid");

        assertThatCode(() -> validator.validate(request, Set.of("officeIds")))
                .doesNotThrowAnyException();
    }
}
