package com.dearrudam.event.control;

import com.dearrudam.event.entity.Event;
import com.dearrudam.event.entity.EventRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class EventCatalog {

    @Inject
    EventRepository events;

    public EventPage page(int page, int size) {
        var totalItems = events.count();
        var totalPages = totalItems == 0 ? 0 : (totalItems + size - 1) / size;
        List<Event> items = List.of();
        if (totalPages > 0 && page <= totalPages) {
            items = events.pageByStart(page - 1, size);
        }
        return new EventPage(items, page, size, totalItems, totalPages);
    }

    public Event byId(UUID id) {
        return events.findByIdOptional(id).orElseThrow(EventNotFoundException::new);
    }
}
