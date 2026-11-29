package com.dearrudam.user.boundary;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProfileUpdateRequest(
        @Pattern(regexp = InputPatterns.NON_BLANK_WHEN_PRESENT, message = "must not be blank") @Size(max = 255) String name,
        @Pattern(regexp = InputPatterns.NON_BLANK_WHEN_PRESENT, message = "must not be blank") String bio) {
}
