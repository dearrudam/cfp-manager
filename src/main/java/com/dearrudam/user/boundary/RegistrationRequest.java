package com.dearrudam.user.boundary;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.dearrudam.user.control.RegistrationInput;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistrationRequest(
        @NotBlank @Size(max = 255) String name,
        @NotBlank @Email @Size(max = 255) @JsonDeserialize(using = NormalizedEmailDeserializer.class) String email,
        @PasswordPolicy String password,
        @OptionalNonBlank(max = 1000) String bio) {

    RegistrationInput toInput() {
        return new RegistrationInput(name, email, password, bio);
    }
}
