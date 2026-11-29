package com.dearrudam.draft.boundary;

import com.dearrudam.draft.entity.Draft;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;

public record DraftResponse(
        Long id,
        String title,
        @JsonProperty("abstract") String abstractText,
        Draft.Level level,
        int durationMinutes,
        Long ownerId,
        String ownerName,
        Instant createdAt,
        Instant updatedAt) {
}
