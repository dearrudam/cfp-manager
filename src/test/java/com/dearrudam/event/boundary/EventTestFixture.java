package com.dearrudam.event.boundary;

import com.dearrudam.event.entity.Event;
import com.dearrudam.event.entity.EventRepository;
import com.dearrudam.user.entity.User;
import com.dearrudam.user.entity.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class EventTestFixture {

    @Inject
    EventRepository events;

    @Inject
    UserRepository users;

    @Transactional
    public void reset() {
        events.deleteAll();
    }

    @Transactional
    public Event create(String name, User owner, Instant startAt, Instant endAt) {
        return create(name, "Description for " + name, owner, startAt, endAt);
    }

    @Transactional
    public Event create(String name, String description, User owner, Instant startAt, Instant endAt) {
        var event = new Event();
        event.id = UUID.randomUUID();
        event.name = name;
        event.description = description;
        event.startAt = startAt;
        event.endAt = endAt;
        event.owner = users.findByIdOptional(owner.id).orElseThrow();
        events.persist(event);
        return event;
    }

    public Optional<Event> findById(UUID id) {
        return events.findByIdOptional(id);
    }

    public long count() {
        return events.count();
    }
}
