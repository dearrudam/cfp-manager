package com.dearrudam.cfp.boundary;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import java.time.Instant;

public record CfpCreateRequest(@JsonDeserialize(using = StrictStringDeserializer.class) String submissionDeadline) {

    static Instant deadlineOf(CfpCreateRequest request) {
        return request == null ? null : SubmissionDeadlines.optional(request.submissionDeadline());
    }
}
