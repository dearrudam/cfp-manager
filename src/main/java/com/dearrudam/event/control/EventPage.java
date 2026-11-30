package com.dearrudam.event.control;

import com.dearrudam.event.entity.Event;
import java.util.List;

public record EventPage(List<Event> items, int page, int size, long totalItems, long totalPages) {
}
