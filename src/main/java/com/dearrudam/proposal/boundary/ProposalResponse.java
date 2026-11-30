package com.dearrudam.proposal.boundary;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ProposalResponse(
        UUID id,
        String title,
        @JsonProperty("abstract") String abstractText,
        String level,
        int durationMinutes,
        String status,
        UUID cfpId,
        UUID eventId,
        UserReferenceResponse owner,
        List<UserReferenceResponse> speakers,
        UUID draftId) {
}
