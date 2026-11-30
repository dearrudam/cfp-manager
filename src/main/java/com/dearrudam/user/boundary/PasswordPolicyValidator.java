package com.dearrudam.user.boundary;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordPolicyValidator implements ConstraintValidator<PasswordPolicy, String> {

    static final String SPECIALS = "!@#$%&_";

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank() || value.length() > 128) {
            return false;
        }
        var digits = value.chars().filter(Character::isDigit).count();
        var asciiLetters = value.chars().filter(PasswordPolicyValidator::isAsciiLetter).count();
        var uppercaseLetters = value.chars().filter(PasswordPolicyValidator::isAsciiUppercase).count();
        var specials = value.chars().filter(character -> SPECIALS.indexOf(character) >= 0).count();
        return digits >= 3 && asciiLetters >= 3 && uppercaseLetters >= 1 && specials >= 2;
    }

    static boolean isAsciiLetter(int character) {
        return character >= 'a' && character <= 'z' || character >= 'A' && character <= 'Z';
    }

    static boolean isAsciiUppercase(int character) {
        return character >= 'A' && character <= 'Z';
    }
}
