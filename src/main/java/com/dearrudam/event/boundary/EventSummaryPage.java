package com.dearrudam.event.boundary;

import java.util.List;

public record EventSummaryPage(List<EventSummary> items, int page, int size, long totalItems, long totalPages) {
}
