package com.dearrudam.proposal.control;

import com.dearrudam.proposal.entity.ProposalRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.UUID;

@ApplicationScoped
public class ProposalEvaluationTransition {

    @Inject
    ProposalRepository proposals;

    @Transactional
    public long moveSubmittedToEvaluation(UUID cfpId) {
        return proposals.moveSubmittedToEvaluation(cfpId);
    }
}
