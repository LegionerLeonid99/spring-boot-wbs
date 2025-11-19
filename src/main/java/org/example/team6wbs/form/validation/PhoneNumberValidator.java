package org.example.team6wbs.form.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

/**
 * Validator implementation for phone number validation.
 * Supports various US phone number formats.
 */
public class PhoneNumberValidator implements ConstraintValidator<ValidPhoneNumber, String> {

    // Pattern for US phone numbers: supports formats like:
    // 123-456-7890, 123.456.7890, (123) 456-7890, 1234567890, +1 123-456-7890
    private static final Pattern PHONE_PATTERN = Pattern.compile(
        "^(\\+?1[-.]?)?\\(?([0-9]{3})\\)?[-.]?([0-9]{3})[-.]?([0-9]{4})$"
    );

    @Override
    public void initialize(ValidPhoneNumber constraintAnnotation) {
        // No initialization needed
    }

    @Override
    public boolean isValid(String phoneNumber, ConstraintValidatorContext context) {
        // Null or empty values should be handled by @NotNull or @NotBlank
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return true;
        }

        // Remove all whitespace and validate
        String cleaned = phoneNumber.replaceAll("\\s+", "");
        return PHONE_PATTERN.matcher(cleaned).matches();
    }
}

