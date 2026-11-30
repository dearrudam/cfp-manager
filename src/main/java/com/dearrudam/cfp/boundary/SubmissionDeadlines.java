package com.dearrudam.cfp.boundary;

import com.dearrudam.cfp.control.InvalidCfpInputException;
import java.time.Instant;
import java.time.format.DateTimeParseException;

interface SubmissionDeadlines {

    String FIELD = "submissionDeadline";

    /// Returns `null` when the deadline is omitted or null.
    static Instant optional(String value) {
        return value == null ? null : parse(value);
    }

    static Instant required(String value) {
        if (value == null) {
            throw new InvalidCfpInputException(FIELD, "submissionDeadline is required");
        }
        return parse(value);
    }

    static Instant parse(String value) {
        try {
            return Instant.parse(value);
        } catch (DateTimeParseException _) {
            throw new InvalidCfpInputException(FIELD, "submissionDeadline must be a valid instant");
        }
    }
}
