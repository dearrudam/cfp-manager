package com.dearrudam.evaluation.boundary;

import java.util.UUID;

public record EvaluationResponse(UUID id, UUID proposalId, int score) {
}
