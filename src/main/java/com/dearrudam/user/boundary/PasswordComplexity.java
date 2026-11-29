package com.dearrudam.user.boundary;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Target({ ElementType.FIELD, ElementType.PARAMETER, ElementType.ANNOTATION_TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PasswordComplexityValidator.class)
public @interface PasswordComplexity {

    String message() default "must contain at least 3 digits, at least 3 ASCII letters including at least 1 uppercase letter, and at least 2 characters from !@#$%&_";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
