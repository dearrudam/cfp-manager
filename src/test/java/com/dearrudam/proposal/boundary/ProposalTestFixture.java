package com.dearrudam.proposal.boundary;

import com.dearrudam.cfp.entity.Cfp;
import com.dearrudam.cfp.entity.CfpCommitteeMemberRepository;
import com.dearrudam.cfp.entity.CfpRepository;
import com.dearrudam.cfp.entity.CfpStatus;
import com.dearrudam.draft.entity.Draft;
import com.dearrudam.draft.entity.DraftRepository;
import com.dearrudam.event.entity.Event;
import com.dearrudam.event.entity.EventRepository;
import com.dearrudam.proposal.entity.Proposal;
import com.dearrudam.proposal.entity.ProposalRepository;
import com.dearrudam.proposal.entity.ProposalSpeaker;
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
public class ProposalTestFixture {

    static final Instant EVENT_START = Instant.parse("2027-04-10T10:00:00Z");
    static final Instant EVENT_END = Instant.parse("2027-04-10T12:00:00Z");

    @Inject
    ProposalSpeakerRepository speakers;

    @Inject
    ProposalRepository proposals;

    @Inject
    CfpCommitteeMemberRepository members;

    @Inject
    CfpRepository cfps;

    @Inject
    DraftRepository drafts;

    @Inject
    EventRepository events;

    @Inject
    UserRepository users;

    @Transactional
    public void reset() {
        speakers.deleteAll();
        proposals.deleteAll();
        members.deleteAll();
        cfps.deleteAll();
        drafts.deleteAll();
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
        var event = new Event();
        event.id = UUID.randomUUID();
        event.name = "Proposal Event";
        event.description = "Event used by proposal tests";
        event.startAt = EVENT_START;
        event.endAt = EVENT_END;
        event.owner = users.findByIdOptional(owner.id).orElseThrow();
        events.persist(event);
        return event;
    }

    @Transactional
    public Cfp createCfp(Event event, CfpStatus status) {
        return createCfp(event, status, EVENT_START);
    }

    @Transactional
    public Cfp createCfp(Event event, CfpStatus status, Instant submissionDeadline) {
        var cfp = new Cfp();
        cfp.id = UUID.randomUUID();
        cfp.event = events.findByIdOptional(event.id).orElseThrow();
        cfp.status = status;
        cfp.submissionDeadline = submissionDeadline;
        cfp.openedAt = status == CfpStatus.OPEN ? EVENT_START : null;
        cfps.persist(cfp);
        return cfp;
    }

    @Transactional
    public Event openEventWithCfp(User coordinator) {
        var event = createEvent(coordinator);
        createCfp(event, CfpStatus.OPEN);
        return event;
    }

    @Transactional
    public Proposal createProposal(User owner, Cfp cfp, String title, ProposalStatus status, Instant createdAt) {
        var proposal = new Proposal();
        proposal.id = UUID.randomUUID();
        proposal.cfp = cfps.findByIdOptional(cfp.id).orElseThrow();
        proposal.owner = users.findByIdOptional(owner.id).orElseThrow();
        proposal.title = title;
        proposal.abstractText = title + " abstract";
        proposal.level = TalkLevel.INTERMEDIATE;
        proposal.durationMinutes = 45;
        proposal.status = status;
        proposal.createdAt = createdAt;
        proposals.persist(proposal);
        return proposal;
    }

    @Transactional
    public ProposalSpeaker addSpeaker(Proposal proposal, User user) {
        var speaker = new ProposalSpeaker();
        speaker.id = UUID.randomUUID();
        speaker.proposal = proposals.findByIdOptional(proposal.id).orElseThrow();
        speaker.user = users.findByIdOptional(user.id).orElseThrow();
        speakers.persist(speaker);
        return speaker;
    }

    public Optional<Proposal> findProposal(UUID id) {
        return proposals.findByIdOptional(id);
    }

    public Optional<ProposalSpeaker> findSpeaker(UUID proposalId, UUID userId) {
        return speakers.findByProposalIdAndUserId(proposalId, userId);
    }

    public Optional<Draft> findDraft(UUID id) {
        return drafts.findByIdOptional(id);
    }

    public long countProposals() {
        return proposals.count();
    }

    public long countSpeakers(UUID proposalId) {
        return speakers.findByProposalId(proposalId).size();
    }

    public long countDrafts() {
        return drafts.count();
    }
}
