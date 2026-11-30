package com.dearrudam.user.boundary;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.dearrudam.user.control.CredentialsInput;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank @Email @Size(max = 255) @JsonDeserialize(using = NormalizedEmailDeserializer.class) String email,
        @NotBlank String password) {

    CredentialsInput toInput() {
        return new CredentialsInput(email, password);
    }
}
