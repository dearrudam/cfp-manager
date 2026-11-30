package com.dearrudam.evaluation.control;

import com.dearrudam.cfp.entity.CfpCommitteeMemberRepository;
import com.dearrudam.evaluation.entity.Evaluation;
import com.dearrudam.evaluation.entity.EvaluationRepository;
import com.dearrudam.proposal.entity.ProposalRepository;
import com.dearrudam.proposal.entity.ProposalSpeakerRepository;
import com.dearrudam.proposal.entity.ProposalStatus;
import com.dearrudam.user.entity.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.UUID;

@ApplicationScoped
public class Evaluations {

    @Inject
    EvaluationRepository evaluations;

    @Inject
    ProposalRepository proposals;

    @Inject
    ProposalSpeakerRepository speakers;

    @Inject
    CfpCommitteeMemberRepository committeeMembers;

    @Inject
    UserRepository users;

    @Transactional
    public Evaluation submit(String callerEmail, UUID proposalId, int score) {
        var proposal = proposals.findByIdOptional(proposalId).orElseThrow(EvaluationNotFoundException::new);
        var caller = users.findByEmail(callerEmail).orElseThrow(EvaluationForbiddenException::new);
        if (committeeMembers.findByCfpIdAndUserId(proposal.cfp.id, caller.id).isEmpty()) {
            throw new EvaluationForbiddenException();
        }
        if (proposal.owner.id.equals(caller.id) || speakers.findByProposalIdAndUserId(proposal.id, caller.id).isPresent()) {
            throw new EvaluationForbiddenException();
        }
        if (proposal.status != ProposalStatus.EVAL) {
            throw new EvaluationConflictException("proposal is not under evaluation");
        }
        if (evaluations.findByProposalIdAndEvaluatorId(proposal.id, caller.id).isPresent()) {
            throw new EvaluationConflictException("evaluation already exists");
        }
        var evaluation = new Evaluation();
        evaluation.id = UUID.randomUUID();
        evaluation.proposal = proposal;
        evaluation.evaluator = caller;
        evaluation.score = score;
        evaluations.persist(evaluation);
        return evaluation;
    }
}
