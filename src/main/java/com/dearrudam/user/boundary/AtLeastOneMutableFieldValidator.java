package com.dearrudam.user.boundary;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class AtLeastOneMutableFieldValidator implements ConstraintValidator<AtLeastOneMutableField, ProfileUpdateRequest> {

    @Override
    public boolean isValid(ProfileUpdateRequest request, ConstraintValidatorContext context) {
        return request == null || request.name() != null || request.bio() != null;
    }
}
