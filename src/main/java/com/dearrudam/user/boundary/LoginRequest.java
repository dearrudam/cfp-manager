package com.dearrudam.user.boundary;

import com.dearrudam.user.control.EmailNormalization;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank String password) {

    public LoginRequest {
        if (email != null) {
            email = EmailNormalization.normalize(email);
        }
    }
}
