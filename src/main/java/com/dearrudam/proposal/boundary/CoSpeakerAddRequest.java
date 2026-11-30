package com.dearrudam.proposal.boundary;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record CoSpeakerAddRequest(@JsonDeserialize(using = StrictUuidDeserializer.class) @NotNull UUID userId) {
}
