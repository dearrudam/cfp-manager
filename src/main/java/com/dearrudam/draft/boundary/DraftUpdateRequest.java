package com.dearrudam.draft.boundary;

import com.dearrudam.draft.control.DraftUpdateInput;
import com.dearrudam.draft.entity.Draft;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record DraftUpdateRequest(
        @JsonDeserialize(using = StrictStringDeserializer.class) @Size(max = 255) @Pattern(regexp = "(?s).*\\S.*") String title,
        @JsonProperty("abstract") @JsonDeserialize(using = StrictStringDeserializer.class) @Pattern(regexp = "(?s).*\\S.*") String abstractText,
        @JsonDeserialize(using = StrictStringDeserializer.class) @Pattern(regexp = "BEGINNER|INTERMEDIATE|ADVANCED") String level,
        @JsonDeserialize(using = StrictIntegerDeserializer.class) @Min(1) Integer durationMinutes) {

    DraftUpdateInput toInput() {
        var parsedLevel = level == null ? null : Draft.Level.valueOf(level);
        return new DraftUpdateInput(title, abstractText, parsedLevel, durationMinutes);
    }
}
