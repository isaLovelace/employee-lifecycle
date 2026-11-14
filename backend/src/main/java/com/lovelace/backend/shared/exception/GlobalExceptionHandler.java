package com.lovelace.backend.shared.exception;

import com.lovelace.backend.shared.error.ErrorResponse;
import com.lovelace.backend.shared.error.ErrorCode;
import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(UnknownQueryParametersException.class)
  public ResponseEntity<ErrorResponse> handleUnknownQueryParameters(final UnknownQueryParametersException ex) {
    final Map<String, Object> errors = new HashMap<>();
    ex.getParameterNames().forEach(name -> errors.put(name, "Unknown query parameter"));

    return ResponseEntity.status(ex.getStatus())
        .body(new ErrorResponse(ex.getErrorCode(), errors));
  }

  @ExceptionHandler(BaseAppException.class)
  public ResponseEntity<ErrorResponse> handleBaseException(final BaseAppException ex) {

    final ErrorResponse response = new ErrorResponse(ex.getErrorCode());

    return ResponseEntity.status(ex.getStatus()).body(response);
  }


  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidation(final MethodArgumentNotValidException ex) {

   final Map<String, Object> errors = new HashMap<>();
   ex.getBindingResult().getFieldErrors().forEach(error ->
        errors.put(error.getField(), error.getDefaultMessage())
    );

   final ErrorResponse response = new ErrorResponse(
        ErrorCode.INVALID_REQUEST,
        errors
    );

    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ErrorResponse> handleMalformedRequest() {

    final ErrorResponse response = new ErrorResponse(ErrorCode.BAD_REQUEST);
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
  }

}
