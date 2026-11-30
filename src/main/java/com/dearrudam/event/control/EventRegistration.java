package com.dearrudam.event.control;

import com.dearrudam.event.entity.Event;
import com.dearrudam.event.entity.EventRepository;
import com.dearrudam.user.control.OwnProfile;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.UUID;

@ApplicationScoped
public class EventRegistration {

    @Inject
    EventRepository events;

    @Inject
    OwnProfile owners;

    @Transactional
    public Event create(String callerEmail, EventCreateInput input) {
        if (!input.endAt().isAfter(input.startAt())) {
            throw new InvalidEventInputException("endAt", "endAt must be after startAt");
        }
        var owner = owners.get(callerEmail);
        var event = new Event();
        event.id = UUID.randomUUID();
        event.name = input.name();
        event.description = input.description();
        event.startAt = input.startAt();
        event.endAt = input.endAt();
        event.owner = owner;
        events.persist(event);
        return event;
    }
}
