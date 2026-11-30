package com.dearrudam.proposal.boundary;

import com.dearrudam.proposal.control.ProposalUpdateInput;
import com.dearrudam.proposal.entity.TalkLevel;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProposalUpdateRequest(
        @JsonDeserialize(using = StrictStringDeserializer.class) @NotBlank @Size(max = 255) String title,
        @JsonProperty("abstract") @JsonDeserialize(using = StrictStringDeserializer.class) @NotBlank String abstractText,
        @JsonDeserialize(using = StrictStringDeserializer.class) @NotBlank @Pattern(regexp = "BEGINNER|INTERMEDIATE|ADVANCED") String level,
        @JsonDeserialize(using = StrictIntegerDeserializer.class) @NotNull @Min(1) Integer durationMinutes) {

    ProposalUpdateInput toInput() {
        return new ProposalUpdateInput(title, abstractText, TalkLevel.valueOf(level), durationMinutes);
    }
}
