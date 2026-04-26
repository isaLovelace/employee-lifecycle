package com.lovelace.backend.shared.error;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

  INVALID_REQUEST("Invalid request"),
  BAD_REQUEST("Bad request body: malformed JSON or invalid field types"),

  DEPARTMENT_NOT_FOUND("Department not found"),
  OFFICE_NOT_FOUND("Office not found"),
  EMPLOYEE_NOT_FOUND("Employee not found"),

  DUPLICATED_EMAIL("Email already in use");

  private final String message;

}
