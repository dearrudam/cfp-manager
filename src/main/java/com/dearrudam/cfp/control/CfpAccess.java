package com.dearrudam.cfp.control;

import com.dearrudam.cfp.entity.Cfp;
import com.dearrudam.cfp.entity.CfpRepository;
import com.dearrudam.event.control.EventNotFoundException;
import com.dearrudam.event.entity.Event;
import com.dearrudam.event.entity.EventRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.UUID;

@ApplicationScoped
public class CfpAccess {

    @Inject
    EventRepository events;

    @Inject
    CfpRepository cfps;

    Event eventById(UUID eventId) {
        return events.findByIdOptional(eventId).orElseThrow(EventNotFoundException::new);
    }

    Cfp cfpByEventId(UUID eventId) {
        eventById(eventId);
        return cfps.findByEventId(eventId).orElseThrow(CfpNotFoundException::new);
    }

    Cfp ownedCfp(String callerEmail, UUID eventId) {
        var cfp = cfpByEventId(eventId);
        requireOwner(callerEmail, cfp.event);
        return cfp;
    }

    void requireOwner(String callerEmail, Event event) {
        if (!event.owner.email.equals(callerEmail)) {
            throw new CfpForbiddenException();
        }
    }
}
