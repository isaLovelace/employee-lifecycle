package com.lovelace.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.lovelace.backend.enums.ErrorCode;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Data Transfer Object for Error response.")
public record ErrorResponse(

    @Schema(description = "Mapping code between frontend and backend", example = "INVALID_REQUEST/EMPLOYEE_NOT_FOUND/DUPLICATE_EMAIL/...")
    ErrorCode errorCode,

    @Schema(description = "The error message", example = "Invalid request/Employee not found/...")
    String message,

    @Schema(description = "Additional details about the error")
    Map<String, Object> details,

    @Schema(description = "The timestamp when the error occurred", example = "2024-01-01T12:00:00Z")
    OffsetDateTime timestamp) {

  public ErrorResponse(ErrorCode errorCode) {
    this(errorCode, errorCode.getMessage(), null, OffsetDateTime.now(ZoneOffset.UTC));
  }

  public ErrorResponse(ErrorCode errorCode, Map<String, Object> details) {
    this(errorCode, errorCode.getMessage(), details, OffsetDateTime.now(ZoneOffset.UTC));
  }

}
