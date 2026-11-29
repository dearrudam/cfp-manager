package com.dearrudam.event.control;

import com.dearrudam.event.entity.Event;
import com.dearrudam.event.entity.EventRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class EventDirectory {

    @Inject
    EventRepository events;

    public List<Event> all() {
        return events.listOrderedByStartAt();
    }

    public Event byId(long id) {
        return Optional.ofNullable(events.findById(id))
                .orElseThrow(EventNotFoundException::new);
    }
}
