package com.dearrudam.event.boundary;

import java.time.Instant;

public record EventResponse(
        Long id,
        String name,
        String description,
        Instant startAt,
        Instant endAt,
        Long ownerId,
        String ownerName,
        Instant createdAt) {
}
