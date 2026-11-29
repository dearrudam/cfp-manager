package com.dearrudam.draft.boundary;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/// Reports violations against the JSON field name `abstract`, which cannot be used as a Java record component name.
@ApplicationScoped
public class DraftAbstractValidator implements ConstraintValidator<ValidDraftAbstract, Object> {

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (validAbstractText(value)) {
            return true;
        }
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                .addPropertyNode("abstract")
                .addConstraintViolation();
        return false;
    }

    boolean validAbstractText(Object value) {
        return switch (value) {
            case DraftCreateRequest request -> request.abstractText() != null && !request.abstractText().isBlank();
            case DraftUpdateRequest request -> request.abstractText() == null || !request.abstractText().isBlank();
            default -> true;
        };
    }
}
