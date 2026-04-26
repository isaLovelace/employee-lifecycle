package com.lovelace.backend.shared.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom validation annotation to ensure that a field is not blank if it is present (not null).
 */
@Target( {ElementType.FIELD})
@Retention( RetentionPolicy.RUNTIME)
@Constraint( validatedBy = NotBlankIfPresentValidator.class)
@Documented
public @interface NotBlankIfPresent {
  String message() default "Field must not be empty or blank if present";
  Class<?>[] groups() default {};
  Class<? extends Payload>[] payload() default {};
}
