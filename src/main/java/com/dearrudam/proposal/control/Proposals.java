package com.dearrudam.proposal.control;

import com.dearrudam.cfp.control.CfpNotFoundException;
import com.dearrudam.cfp.entity.Cfp;
import com.dearrudam.cfp.entity.CfpRepository;
import com.dearrudam.cfp.entity.CfpStatus;
import com.dearrudam.draft.entity.Draft;
import com.dearrudam.draft.entity.DraftRepository;
import com.dearrudam.event.control.EventNotFoundException;
import com.dearrudam.event.entity.EventRepository;
import com.dearrudam.proposal.entity.Proposal;
import com.dearrudam.proposal.entity.ProposalRepository;
import com.dearrudam.proposal.entity.ProposalSpeaker;
import com.dearrudam.proposal.entity.ProposalSpeakerRepository;
import com.dearrudam.proposal.entity.ProposalStatus;
import com.dearrudam.user.entity.User;
import com.dearrudam.user.entity.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class Proposals {

    @Inject
    ProposalRepository proposals;

    @Inject
    ProposalSpeakerRepository speakers;

    @Inject
    CfpRepository cfps;

    @Inject
    EventRepository events;

    @Inject
    UserRepository users;

    @Inject
    DraftRepository drafts;

    @Transactional
    public ProposalView create(String callerEmail, ProposalCreateInput input) {
        var owner = ownerFor(callerEmail);
        var event = events.findByIdOptional(input.eventId()).orElseThrow(EventNotFoundException::new);
        var cfp = cfps.findByEventId(event.id).orElseThrow(CfpNotFoundException::new);
        requireOpen(cfp);
        var now = Instant.now();
        if (cfp.deadlinePassedAt(now)) {
            throw new ProposalConflictException("submission deadline passed");
        }
        var draft = input.saveAsDraft() ? copyAsDraft(owner, input) : null;
        var proposal = new Proposal();
        proposal.id = UUID.randomUUID();
        proposal.cfp = cfp;
        proposal.owner = owner;
        proposal.draft = draft;
        proposal.title = input.title();
        proposal.abstractText = input.abstractText();
        proposal.level = input.level();
        proposal.durationMinutes = input.durationMinutes();
        proposal.status = ProposalStatus.SUBMITTED;
        proposal.createdAt = now;
        proposals.persist(proposal);
        return view(proposal);
    }

    public ProposalPage list(String callerEmail, int page, int size) {
        var owner = ownerFor(callerEmail);
        var totalItems = proposals.countByOwner(owner.id);
        var totalPages = totalItems == 0 ? 0 : (totalItems + size - 1) / size;
        List<ProposalView> items = List.of();
        if (totalPages > 0 && page <= totalPages) {
            items = proposals.pageByOwner(owner.id, page - 1, size).stream()
                    .map(this::view)
                    .toList();
        }
        return new ProposalPage(items, page, size, totalItems, totalPages);
    }

    public ProposalView get(UUID id) {
        return view(proposalById(id));
    }

    @Transactional
    public ProposalView update(String callerEmail, UUID id, ProposalUpdateInput input) {
        var proposal = ownedProposal(callerEmail, id);
        requireOpen(proposal.cfp);
        proposal.title = input.title();
        proposal.abstractText = input.abstractText();
        proposal.level = input.level();
        proposal.durationMinutes = input.durationMinutes();
        return view(proposal);
    }

    @Transactional
    public ProposalView addCoSpeaker(String callerEmail, UUID id, UUID userId) {
        var proposal = ownedProposal(callerEmail, id);
        requireOpen(proposal.cfp);
        var user = users.findByIdOptional(userId).orElseThrow(ProposalUserNotFoundException::new);
        if (user.id.equals(proposal.owner.id)) {
            throw new ProposalConflictException("user is proposal owner");
        }
        if (speakers.findByProposalIdAndUserId(proposal.id, user.id).isPresent()) {
            throw new ProposalConflictException("user already co-speaker");
        }
        var speaker = new ProposalSpeaker();
        speaker.id = UUID.randomUUID();
        speaker.proposal = proposal;
        speaker.user = user;
        speakers.persist(speaker);
        return view(proposal);
    }

    Draft copyAsDraft(User owner, ProposalCreateInput input) {
        var draft = new Draft();
        draft.id = UUID.randomUUID();
        draft.owner = owner;
        draft.title = input.title();
        draft.abstractText = input.abstractText();
        draft.level = Draft.Level.valueOf(input.level().name());
        draft.durationMinutes = input.durationMinutes();
        draft.createdAt = Instant.now();
        drafts.persist(draft);
        return draft;
    }

    Proposal proposalById(UUID id) {
        return proposals.findByIdOptional(id).orElseThrow(ProposalNotFoundException::new);
    }

    Proposal ownedProposal(String callerEmail, UUID id) {
        var owner = ownerFor(callerEmail);
        var proposal = proposalById(id);
        if (!proposal.owner.id.equals(owner.id)) {
            throw new ProposalForbiddenException();
        }
        return proposal;
    }

    User ownerFor(String callerEmail) {
        return users.findByEmail(callerEmail).orElseThrow(ProposalForbiddenException::new);
    }

    void requireOpen(Cfp cfp) {
        if (cfp.status != CfpStatus.OPEN) {
            throw new ProposalConflictException("cfp not open");
        }
    }

    ProposalView view(Proposal proposal) {
        return new ProposalView(proposal, speakers.findByProposalId(proposal.id).stream()
                .map(speaker -> speaker.user)
                .toList());
    }
}
