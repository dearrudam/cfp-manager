package com.dearrudam.cfp.control;

import com.dearrudam.cfp.entity.Cfp;
import com.dearrudam.cfp.entity.CfpCommitteeMemberRepository;
import com.dearrudam.cfp.entity.CfpRepository;
import com.dearrudam.cfp.entity.CfpStatus;
import com.dearrudam.event.entity.Event;
import com.dearrudam.proposal.control.ProposalEvaluationTransition;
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

    @Inject
    ProposalEvaluationTransition proposalEvaluation;

    public Cfp byEventId(UUID eventId) {
        return access.cfpByEventId(eventId);
    }

    @Transactional
    public Cfp create(String callerEmail, UUID eventId, Instant requestedDeadline) {
        var event = access.eventById(eventId);
        access.requireOwner(callerEmail, event);
        var deadline = requestedDeadline == null ? event.startAt : validDeadline(requestedDeadline, event);
        if (cfps.findByEventId(eventId).isPresent()) {
            throw new CfpConflictException("cfp already exists");
        }
        var cfp = new Cfp();
        cfp.id = UUID.randomUUID();
        cfp.event = event;
        cfp.status = CfpStatus.CLOSED;
        cfp.submissionDeadline = deadline;
        cfps.persist(cfp);
        return cfp;
    }

    @Transactional
    public Cfp open(String callerEmail, UUID eventId, Instant requestedDeadline) {
        var cfp = access.ownedCfp(callerEmail, eventId);
        var deadline = requestedDeadline == null ? cfp.submissionDeadline : validDeadline(requestedDeadline, cfp.event);
        if (cfp.status == CfpStatus.OPEN) {
            throw new CfpConflictException("cfp already open");
        }
        if (committeeMembers.countByCfpId(cfp.id) == 0) {
            throw new CfpConflictException("cfp has no committee members");
        }
        var now = Instant.now();
        if (now.isAfter(deadline)) {
            throw new CfpConflictException("submission deadline passed");
        }
        cfp.submissionDeadline = deadline;
        cfp.status = CfpStatus.OPEN;
        cfp.openedAt = now;
        cfp.closedAt = null;
        return cfp;
    }

    @Transactional
    public Cfp updateDeadline(String callerEmail, UUID eventId, Instant deadline) {
        var cfp = access.ownedCfp(callerEmail, eventId);
        cfp.submissionDeadline = validDeadline(deadline, cfp.event);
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
        proposalEvaluation.moveSubmittedToEvaluation(cfp.id);
        return cfp;
    }

    Instant validDeadline(Instant deadline, Event event) {
        if (deadline.isAfter(event.startAt)) {
            throw new InvalidCfpInputException("submissionDeadline", "submissionDeadline must not be after event start");
        }
        return deadline;
    }
}
