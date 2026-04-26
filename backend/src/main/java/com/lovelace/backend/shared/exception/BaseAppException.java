package com.lovelace.backend.shared.exception;

import com.lovelace.backend.shared.error.ErrorCode;
import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Base exception class for application-specific exceptions. Provides a reusable structure for error code + HTTP
 * status.
 */
@Getter
public abstract class BaseAppException extends RuntimeException {

  private final ErrorCode errorCode;
  private final HttpStatus status;

  protected BaseAppException(final ErrorCode errorCode, final HttpStatus status) {
    super(errorCode.getMessage());
    this.errorCode = errorCode;
    this.status = status;
  }

  protected BaseAppException(final ErrorCode errorCode, final HttpStatus status, final Throwable cause) {
    super(errorCode.getMessage(), cause);
    this.errorCode = errorCode;
    this.status = status;
  }

}
