package com.dearrudam.cfp.boundary;

import java.time.Instant;
import java.util.UUID;

public record CfpResponse(
        UUID id,
        UUID eventId,
        String status,
        Instant openedAt,
        Instant closedAt) {
}
