package com.dearrudam.user.boundary;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class OptionalNonBlankValidator implements ConstraintValidator<OptionalNonBlank, String> {

    int max;

    @Override
    public void initialize(OptionalNonBlank constraintAnnotation) {
        max = constraintAnnotation.max();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value == null || !value.isBlank() && value.length() <= max;
    }
}
