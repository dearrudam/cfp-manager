package com.dearrudam.event.control;

import com.dearrudam.event.entity.Event;
import com.dearrudam.event.entity.EventRepository;
import com.dearrudam.user.control.EmailNormalization;
import com.dearrudam.user.control.UnknownAccountException;
import com.dearrudam.user.entity.User;
import com.dearrudam.user.entity.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Instant;

@ApplicationScoped
public class EventRegistration {

    @Inject
    EventRepository events;

    @Inject
    UserRepository users;

    @Transactional
    public Event register(String name, String description, Instant startAt, Instant endAt, String ownerEmail) {
        if (!endAt.isAfter(startAt)) {
            throw new InvalidEventWindowException();
        }
        var event = new Event();
        event.name = name;
        event.description = description;
        event.startAt = startAt;
        event.endAt = endAt;
        event.owner = owner(ownerEmail);
        event.createdAt = Instant.now();
        events.persist(event);
        return event;
    }

    User owner(String ownerEmail) {
        var normalizedEmail = EmailNormalization.normalize(ownerEmail);
        return users.findByEmail(normalizedEmail)
                .orElseThrow(UnknownAccountException::new);
    }
}
