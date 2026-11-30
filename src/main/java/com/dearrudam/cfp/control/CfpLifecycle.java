package com.dearrudam.cfp.control;

import com.dearrudam.cfp.entity.Cfp;
import com.dearrudam.cfp.entity.CfpCommitteeMemberRepository;
import com.dearrudam.cfp.entity.CfpRepository;
import com.dearrudam.cfp.entity.CfpStatus;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Instant;
import java.util.UUID;

@ApplicationScoped
public class CfpLifecycle {

    @Inject
    CfpRepository cfps;

    @Inject
    CfpCommitteeMemberRepository committeeMembers;

    @Inject
    CfpAccess access;

    public Cfp byEventId(UUID eventId) {
        return access.cfpByEventId(eventId);
    }

    @Transactional
    public Cfp create(String callerEmail, UUID eventId) {
        var event = access.eventById(eventId);
        access.requireOwner(callerEmail, event);
        if (cfps.findByEventId(eventId).isPresent()) {
            throw new CfpConflictException("cfp already exists");
        }
        var cfp = new Cfp();
        cfp.id = UUID.randomUUID();
        cfp.event = event;
        cfp.status = CfpStatus.CLOSED;
        cfps.persist(cfp);
        return cfp;
    }

    @Transactional
    public Cfp open(String callerEmail, UUID eventId) {
        var cfp = access.ownedCfp(callerEmail, eventId);
        if (cfp.status == CfpStatus.OPEN) {
            throw new CfpConflictException("cfp already open");
        }
        if (committeeMembers.countByCfpId(cfp.id) == 0) {
            throw new CfpConflictException("cfp has no committee members");
        }
        cfp.status = CfpStatus.OPEN;
        cfp.openedAt = Instant.now();
        cfp.closedAt = null;
        return cfp;
    }

    @Transactional
    public Cfp close(String callerEmail, UUID eventId) {
        var cfp = access.ownedCfp(callerEmail, eventId);
        if (cfp.status == CfpStatus.CLOSED) {
            throw new CfpConflictException("cfp already closed");
        }
        cfp.status = CfpStatus.CLOSED;
        cfp.closedAt = Instant.now();
        return cfp;
    }
}
