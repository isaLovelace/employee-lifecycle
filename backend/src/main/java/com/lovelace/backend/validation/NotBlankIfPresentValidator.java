package com.lovelace.backend.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class NotBlankIfPresentValidator implements
    ConstraintValidator<NotBlankIfPresent, String> {

  @Override
  public boolean isValid(String value,
      ConstraintValidatorContext constraintValidatorContext) {
    return value == null || !value.isBlank();

  }
}
