package com.lovelace.backend.shared.exception;

import com.lovelace.backend.shared.error.ErrorCode;
import java.util.Set;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class UnknownQueryParametersException extends BaseAppException {

    private final Set<String> parameterNames;

    public UnknownQueryParametersException(Set<String> parameterNames) {
        super(ErrorCode.INVALID_REQUEST, HttpStatus.BAD_REQUEST);
        this.parameterNames = Set.copyOf(parameterNames);
    }
}
