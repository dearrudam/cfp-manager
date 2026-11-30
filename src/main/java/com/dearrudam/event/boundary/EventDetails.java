package com.dearrudam.event.boundary;

import java.time.Instant;
import java.util.UUID;

public record EventDetails(
        UUID id,
        String name,
        String description,
        Instant startAt,
        Instant endAt,
        UUID ownerId,
        String ownerName) {
}
