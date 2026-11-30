package com.dearrudam.cfp.boundary;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record CommitteeMemberAddRequest(
        @JsonDeserialize(using = StrictUuidDeserializer.class) @NotNull UUID userId) {
}
