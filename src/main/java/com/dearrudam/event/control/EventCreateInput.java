package com.dearrudam.event.control;

import java.time.Instant;

public record EventCreateInput(String name, String description, Instant startAt, Instant endAt) {
}
