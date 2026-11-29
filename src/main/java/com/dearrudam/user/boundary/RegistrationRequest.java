package com.dearrudam.user.boundary;

import com.dearrudam.user.control.EmailNormalization;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegistrationRequest(
        @NotBlank @Size(max = 255) String name,
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(max = 128) @PasswordComplexity String password,
        @Pattern(regexp = InputPatterns.NON_BLANK_WHEN_PRESENT, message = "must not be blank") @Size(max = 1000) String bio) {

    public RegistrationRequest {
        if (email != null) {
            email = EmailNormalization.normalize(email);
        }
    }
}
