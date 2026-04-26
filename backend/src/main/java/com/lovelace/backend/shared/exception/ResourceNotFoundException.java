package com.lovelace.backend.shared.exception;

import com.lovelace.backend.shared.error.ErrorCode;
import org.springframework.http.HttpStatus;


/**
 * Exception thrown when a requested resource is not found.
 */
public class ResourceNotFoundException extends BaseAppException {

  public ResourceNotFoundException(final ErrorCode errorCode) {
    super(errorCode, HttpStatus.NOT_FOUND);
  }
}
