package com.dearrudam.event.boundary;

import com.dearrudam.event.control.EventCreateInput;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

public record EventCreateRequest(
        @NotBlank String name,
        @NotBlank String description,
        @NotNull Instant startAt,
        @NotNull Instant endAt) {

    EventCreateInput toInput() {
        return new EventCreateInput(name, description, startAt, endAt);
    }
}
