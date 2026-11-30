package com.dearrudam.draft.boundary;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.UUID;

public record DraftResponse(
        UUID id,
        String title,
        @JsonProperty("abstract") String abstractText,
        String level,
        int durationMinutes) {
}
