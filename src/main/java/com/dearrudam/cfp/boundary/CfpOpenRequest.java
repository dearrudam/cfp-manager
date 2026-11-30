package com.dearrudam.cfp.boundary;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import java.time.Instant;

public record CfpOpenRequest(@JsonDeserialize(using = StrictStringDeserializer.class) String submissionDeadline) {

    static Instant deadlineOf(CfpOpenRequest request) {
        return request == null ? null : SubmissionDeadlines.optional(request.submissionDeadline());
    }
}
