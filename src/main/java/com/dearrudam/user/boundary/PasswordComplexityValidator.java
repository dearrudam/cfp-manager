package com.dearrudam.user.boundary;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordComplexityValidator implements ConstraintValidator<PasswordComplexity, String> {

    static final String SPECIAL_CHARACTERS = "!@#$%&_";

    @Override
    public boolean isValid(String password, ConstraintValidatorContext context) {
        if (password == null) {
            return true;
        }
        var digits = 0;
        var asciiLetters = 0;
        var uppercaseLetters = 0;
        var specialCharacters = 0;
        for (var offset = 0; offset < password.length();) {
            var codePoint = password.codePointAt(offset);
            if (codePoint >= '0' && codePoint <= '9') {
                digits++;
            }
            if (codePoint >= 'A' && codePoint <= 'Z') {
                asciiLetters++;
                uppercaseLetters++;
            } else if (codePoint >= 'a' && codePoint <= 'z') {
                asciiLetters++;
            }
            if (SPECIAL_CHARACTERS.indexOf(codePoint) >= 0) {
                specialCharacters++;
            }
            offset += Character.charCount(codePoint);
        }
        return digits >= 3
                && asciiLetters >= 3
                && uppercaseLetters >= 1
                && specialCharacters >= 2;
    }
}
