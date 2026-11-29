package com.dearrudam.draft.boundary;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@ValidDraftAbstract
public record DraftCreateRequest(
        @NotBlank @Size(max = 255) String title,
        @JsonProperty("abstract") String abstractText,
        @NotBlank @Pattern(regexp = InputPatterns.LEVELS, message = InputPatterns.LEVEL_MESSAGE) String level,
        @NotNull @Min(1) Integer durationMinutes) {
}
