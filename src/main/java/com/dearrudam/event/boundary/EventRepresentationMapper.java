package com.dearrudam.event.boundary;

import com.dearrudam.event.control.EventPage;
import com.dearrudam.event.entity.Event;

interface EventRepresentationMapper {

    static EventSummary summary(Event event) {
        return new EventSummary(event.id, event.name, event.startAt, event.endAt);
    }

    static EventDetails details(Event event) {
        return new EventDetails(event.id, event.name, event.description, event.startAt, event.endAt, event.owner.id,
                event.owner.name);
    }

    static EventSummaryPage page(EventPage page) {
        var items = page.items().stream().map(EventRepresentationMapper::summary).toList();
        return new EventSummaryPage(items, page.page(), page.size(), page.totalItems(), page.totalPages());
    }
}
