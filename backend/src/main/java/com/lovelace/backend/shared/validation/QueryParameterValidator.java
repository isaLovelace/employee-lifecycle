package com.lovelace.backend.shared.validation;

import com.lovelace.backend.shared.exception.UnknownQueryParametersException;
import jakarta.servlet.http.HttpServletRequest;
import java.util.HashSet;
import java.util.Set;
import org.springframework.stereotype.Component;

/** Validates query parameter names against the names accepted by an endpoint. */
@Component
public class QueryParameterValidator {

    public void validate(HttpServletRequest request, Set<String> allowedParameters) {
        Set<String> unknownParameters = new HashSet<>(request.getParameterMap().keySet());
        unknownParameters.removeAll(allowedParameters);
        if (!unknownParameters.isEmpty()) {
            throw new UnknownQueryParametersException(unknownParameters);
        }
    }
}
