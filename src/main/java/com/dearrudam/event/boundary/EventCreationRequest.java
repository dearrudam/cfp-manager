package com.dearrudam.event.boundary;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public record EventCreationRequest(
        @NotBlank @Size(max = 255) String name,
        @NotBlank String description,
        @NotNull Instant startAt,
        @NotNull Instant endAt) {
}
