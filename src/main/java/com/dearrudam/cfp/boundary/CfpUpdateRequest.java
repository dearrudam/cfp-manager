package com.dearrudam.cfp.boundary;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import java.time.Instant;

public record CfpUpdateRequest(@JsonDeserialize(using = StrictStringDeserializer.class) String submissionDeadline) {

    static Instant deadlineOf(CfpUpdateRequest request) {
        return SubmissionDeadlines.required(request == null ? null : request.submissionDeadline());
    }
}
