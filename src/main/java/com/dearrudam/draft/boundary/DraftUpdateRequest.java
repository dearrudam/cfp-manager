package com.dearrudam.draft.boundary;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@ValidDraftAbstract
public record DraftUpdateRequest(
        @Pattern(regexp = InputPatterns.NON_BLANK_WHEN_PRESENT, message = "must not be blank") @Size(max = 255) String title,
        @JsonProperty("abstract") String abstractText,
        @Pattern(regexp = InputPatterns.LEVELS, message = InputPatterns.LEVEL_MESSAGE) String level,
        @Min(1) Integer durationMinutes) {
}
