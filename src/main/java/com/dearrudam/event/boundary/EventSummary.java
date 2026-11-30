package com.dearrudam.event.boundary;

import java.time.Instant;
import java.util.UUID;

public record EventSummary(UUID id, String name, Instant startAt, Instant endAt) {
}
