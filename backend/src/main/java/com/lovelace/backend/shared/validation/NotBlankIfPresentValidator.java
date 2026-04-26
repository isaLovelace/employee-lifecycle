package com.lovelace.backend.shared.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validator to ensure that a String is not blank if it is present (not null).
 */
public class NotBlankIfPresentValidator implements
    ConstraintValidator<NotBlankIfPresent, String> {

  @Override
  public boolean isValid(String value,
      ConstraintValidatorContext constraintValidatorContext) {
    return value == null || !value.isBlank();

  }
}
