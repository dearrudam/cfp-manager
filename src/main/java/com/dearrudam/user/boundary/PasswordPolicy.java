package com.dearrudam.user.boundary;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = PasswordPolicyValidator.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface PasswordPolicy {

    String message() default "must contain at least 3 digits, at least 3 ASCII letters including at least 1 uppercase letter, and at least 2 characters from !@#$%&_";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
