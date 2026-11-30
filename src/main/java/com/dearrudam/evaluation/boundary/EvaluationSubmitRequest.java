package com.dearrudam.evaluation.boundary;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record EvaluationSubmitRequest(
        @JsonDeserialize(using = StrictIntegerDeserializer.class) @NotNull @Min(1) @Max(5) Integer score) {
}
