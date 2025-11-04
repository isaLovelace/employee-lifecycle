package com.lovelace.backend.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

  INVALID_REQUEST("Invalid request"),

  DEPARTMENT_NOT_FOUND("Department not found"),
  OFFICE_NOT_FOUND("Office not found"),
  EMPLOYEE_NOT_FOUND("Employee not found"),

  DUPLICATED_EMAIL("Email already in use");

  private final String message;

}
