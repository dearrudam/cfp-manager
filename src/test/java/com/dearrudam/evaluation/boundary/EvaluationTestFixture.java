package com.dearrudam.evaluation.boundary;

import com.dearrudam.cfp.entity.Cfp;
import com.dearrudam.cfp.entity.CfpCommitteeMember;
import com.dearrudam.cfp.entity.CfpCommitteeMemberRepository;
import com.dearrudam.cfp.entity.CfpRepository;
import com.dearrudam.cfp.entity.CfpStatus;
import com.dearrudam.evaluation.entity.Evaluation;
import com.dearrudam.evaluation.entity.EvaluationRepository;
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
public class EvaluationTestFixture {

    @Inject EvaluationRepository evaluations;
    @Inject ProposalSpeakerRepository speakers;
    @Inject ProposalRepository proposals;
    @Inject CfpCommitteeMemberRepository members;
    @Inject CfpRepository cfps;
    @Inject EventRepository events;
    @Inject UserRepository users;

    @Transactional
    public void reset() {
        evaluations.deleteAll();
        speakers.deleteAll();
        proposals.deleteAll();
        members.deleteAll();
        cfps.deleteAll();
        events.deleteAll();
        users.deleteAll();
    }

    @Transactional
    public User user(String name, String email, Role... roles) {
        var user = new User();
        user.id = UUID.randomUUID();
        user.name = name;
        user.email = email.toLowerCase(Locale.ROOT);
        user.passwordHash = "hash";
        user.roles = new HashSet<>(Set.of(roles));
        users.persist(user);
        return user;
    }

    @Transactional
    public Cfp openCfp(User coordinator) {
        var event = new Event();
        event.id = UUID.randomUUID();
        event.name = "Evaluation Event";
        event.description = "Evaluation Event";
        event.startAt = Instant.parse("2027-01-01T10:00:00Z");
        event.endAt = Instant.parse("2027-01-01T12:00:00Z");
        event.owner = users.findByIdOptional(coordinator.id).orElseThrow();
        events.persist(event);
        var cfp = new Cfp();
        cfp.id = UUID.randomUUID();
        cfp.event = event;
        cfp.status = CfpStatus.OPEN;
        cfp.submissionDeadline = event.startAt;
        cfps.persist(cfp);
        return cfp;
    }

    @Transactional
    public Proposal proposal(User owner, Cfp cfp, ProposalStatus status) {
        var proposal = new Proposal();
        proposal.id = UUID.randomUUID();
        proposal.cfp = cfps.findByIdOptional(cfp.id).orElseThrow();
        proposal.owner = users.findByIdOptional(owner.id).orElseThrow();
        proposal.title = "Proposal";
        proposal.abstractText = "Abstract";
        proposal.level = TalkLevel.BEGINNER;
        proposal.durationMinutes = 30;
        proposal.status = status;
        proposal.createdAt = Instant.now();
        proposals.persist(proposal);
        return proposal;
    }

    @Transactional
    public void member(Cfp cfp, User user) {
        var member = new CfpCommitteeMember();
        member.id = UUID.randomUUID();
        member.cfp = cfps.findByIdOptional(cfp.id).orElseThrow();
        member.user = users.findByIdOptional(user.id).orElseThrow();
        members.persist(member);
    }

    @Transactional
    public void coSpeaker(Proposal proposal, User user) {
        var speaker = new ProposalSpeaker();
        speaker.id = UUID.randomUUID();
        speaker.proposal = proposals.findByIdOptional(proposal.id).orElseThrow();
        speaker.user = users.findByIdOptional(user.id).orElseThrow();
        speakers.persist(speaker);
    }

    @Transactional
    public Evaluation evaluation(Proposal proposal, User evaluator, int score) {
        var evaluation = new Evaluation();
        evaluation.id = UUID.randomUUID();
        evaluation.proposal = proposals.findByIdOptional(proposal.id).orElseThrow();
        evaluation.evaluator = users.findByIdOptional(evaluator.id).orElseThrow();
        evaluation.score = score;
        evaluations.persist(evaluation);
        return evaluation;
    }

    public Optional<Proposal> findProposal(UUID id) {
        return proposals.findByIdOptional(id);
    }

    public Optional<Evaluation> findEvaluation(UUID proposalId, UUID evaluatorId) {
        return evaluations.findByProposalIdAndEvaluatorId(proposalId, evaluatorId);
    }

    public long countEvaluations() {
        return evaluations.count();
    }
}
