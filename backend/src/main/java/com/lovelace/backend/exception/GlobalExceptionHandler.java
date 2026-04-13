package com.lovelace.backend.exception;

import com.lovelace.backend.dto.response.ErrorResponse;
import com.lovelace.backend.enums.ErrorCode;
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
  public ResponseEntity<ErrorResponse> handle(final HttpMessageNotReadableException ex) {

    final ErrorResponse response = new ErrorResponse(ErrorCode.BAD_REQUEST);
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
  }

}
