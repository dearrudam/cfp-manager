package com.dearrudam.cfp.boundary;

import com.dearrudam.cfp.entity.Cfp;
import com.dearrudam.cfp.entity.CfpCommitteeMember;
import com.dearrudam.cfp.entity.CfpCommitteeMemberRepository;
import com.dearrudam.cfp.entity.CfpRepository;
import com.dearrudam.cfp.entity.CfpStatus;
import com.dearrudam.event.entity.Event;
import com.dearrudam.event.entity.EventRepository;
import com.dearrudam.proposal.entity.Proposal;
import com.dearrudam.proposal.entity.ProposalRepository;
import com.dearrudam.proposal.entity.ProposalSpeakerRepository;
import com.dearrudam.proposal.entity.ProposalStatus;
import com.dearrudam.proposal.entity.TalkLevel;
import com.dearrudam.user.entity.Role;
import com.dearrudam.user.entity.User;
import com.dearrudam.user.entity.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Instant;
import java.util.HashSet;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@ApplicationScoped
public class CfpTestFixture {

    static final Instant EVENT_START = Instant.parse("2027-04-10T10:00:00Z");
    static final Instant EVENT_END = Instant.parse("2027-04-10T12:00:00Z");

    @Inject
    ProposalSpeakerRepository proposalSpeakers;

    @Inject
    ProposalRepository proposals;

    @Inject
    CfpRepository cfps;

    @Inject
    CfpCommitteeMemberRepository members;

    @Inject
    EventRepository events;

    @Inject
    UserRepository users;

    @Transactional
    public void reset() {
        proposalSpeakers.deleteAll();
        proposals.deleteAll();
        members.deleteAll();
        cfps.deleteAll();
        events.deleteAll();
        users.deleteAll();
    }

    @Transactional
    public User createUser(String name, String email, Role... roles) {
        var user = new User();
        user.id = UUID.randomUUID();
        user.name = name;
        user.email = email.strip().toLowerCase(Locale.ROOT);
        user.passwordHash = "password-hash";
        user.roles = new HashSet<>(Set.of(roles));
        users.persist(user);
        return user;
    }

    @Transactional
    public Event createEvent(User owner) {
        return createEvent("CFP Event", owner);
    }

    @Transactional
    public Event createEvent(String name, User owner) {
        var event = new Event();
        event.id = UUID.randomUUID();
        event.name = name;
        event.description = "Description for " + name;
        event.startAt = EVENT_START;
        event.endAt = EVENT_END;
        event.owner = users.findByIdOptional(owner.id).orElseThrow();
        events.persist(event);
        return event;
    }

    @Transactional
    public Cfp createCfp(Event event) {
        return createCfp(event, CfpStatus.CLOSED, null, null);
    }

    @Transactional
    public Cfp createCfp(Event event, CfpStatus status, Instant openedAt, Instant closedAt) {
        return createCfp(event, status, openedAt, closedAt, EVENT_START);
    }

    @Transactional
    public Cfp createCfp(Event event, CfpStatus status, Instant openedAt, Instant closedAt, Instant submissionDeadline) {
        var cfp = new Cfp();
        cfp.id = UUID.randomUUID();
        cfp.event = events.findByIdOptional(event.id).orElseThrow();
        cfp.status = status;
        cfp.submissionDeadline = submissionDeadline;
        cfp.openedAt = openedAt;
        cfp.closedAt = closedAt;
        cfps.persist(cfp);
        return cfp;
    }

    @Transactional
    public CfpCommitteeMember addMember(Cfp cfp, User user) {
        var member = new CfpCommitteeMember();
        member.id = UUID.randomUUID();
        member.cfp = cfps.findByIdOptional(cfp.id).orElseThrow();
        member.user = users.findByIdOptional(user.id).orElseThrow();
        members.persist(member);
        return member;
    }

    @Transactional
    public Proposal createProposal(User owner, Cfp cfp, String title, ProposalStatus status) {
        var proposal = new Proposal();
        proposal.id = UUID.randomUUID();
        proposal.cfp = cfps.findByIdOptional(cfp.id).orElseThrow();
        proposal.owner = users.findByIdOptional(owner.id).orElseThrow();
        proposal.title = title;
        proposal.abstractText = title + " abstract";
        proposal.level = TalkLevel.INTERMEDIATE;
        proposal.durationMinutes = 45;
        proposal.status = status;
        proposal.createdAt = Instant.now();
        proposals.persist(proposal);
        return proposal;
    }

    public Optional<Proposal> findProposal(UUID id) {
        return proposals.findByIdOptional(id);
    }

    public Optional<Cfp> findCfp(UUID id) {
        return cfps.findByIdOptional(id);
    }

    public Optional<CfpCommitteeMember> findMember(UUID cfpId, UUID userId) {
        return members.findByCfpIdAndUserId(cfpId, userId);
    }

    public long countCfps() {
        return cfps.count();
    }

    public long countMembers(UUID cfpId) {
        return members.countByCfpId(cfpId);
    }
}
