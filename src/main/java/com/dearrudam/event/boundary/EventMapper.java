package com.dearrudam.event.boundary;

import com.dearrudam.event.entity.Event;

interface EventMapper {

    static EventResponse response(Event event) {
        return new EventResponse(
                event.id,
                event.name,
                event.description,
                event.startAt,
                event.endAt,
                event.owner.id,
                event.owner.name,
                event.createdAt);
    }
}
