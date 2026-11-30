package com.dearrudam.evaluation.entity;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class EvaluationRepository implements PanacheRepositoryBase<Evaluation, UUID> {

    public Optional<Evaluation> findByProposalIdAndEvaluatorId(UUID proposalId, UUID evaluatorId) {
        return find("proposal.id = ?1 and evaluator.id = ?2", proposalId, evaluatorId).firstResultOptional();
    }
}
