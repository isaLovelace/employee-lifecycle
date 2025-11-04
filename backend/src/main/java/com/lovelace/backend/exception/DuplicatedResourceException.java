package com.lovelace.backend.exception;

import com.lovelace.backend.enums.ErrorCode;
import org.springframework.http.HttpStatus;

/**
 * Exception thrown when a duplicate resource is encountered.
 */
public class DuplicatedResourceException extends BaseAppException {

  public DuplicatedResourceException(final ErrorCode errorCode) {
    super(errorCode, HttpStatus.CONFLICT);
  }

}
