package org.example.team6wbs.form.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

/**
 * Custom validation annotation for phone numbers.
 * Validates US phone number formats: (123) 456-7890, 123-456-7890, 123.456.7890, or 1234567890
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PhoneNumberValidator.class)
@Documented
public @interface ValidPhoneNumber {
    String message() default "Invalid phone number format. Use format: 123-456-7890";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}

