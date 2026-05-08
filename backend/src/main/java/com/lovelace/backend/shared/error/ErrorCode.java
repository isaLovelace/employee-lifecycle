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
  CONTRACT_POLICY_NOT_FOUND ("Contract policy not found"),
  EMPLOYEE_CONTRACT_NOT_FOUND("Employee contract not found");

  private final String message;

}
