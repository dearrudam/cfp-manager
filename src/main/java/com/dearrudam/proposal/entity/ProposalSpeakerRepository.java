package com.dearrudam.proposal.entity;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class ProposalSpeakerRepository implements PanacheRepositoryBase<ProposalSpeaker, UUID> {

    static final String BY_PROPOSAL = "select ps from ProposalSpeaker ps join fetch ps.user where ps.proposal.id = :proposalId order by ps.user.name asc, ps.user.id asc";

    public List<ProposalSpeaker> findByProposalId(UUID proposalId) {
        return getEntityManager().createQuery(BY_PROPOSAL, ProposalSpeaker.class)
                .setParameter("proposalId", proposalId)
                .getResultList();
    }

    public Optional<ProposalSpeaker> findByProposalIdAndUserId(UUID proposalId, UUID userId) {
        return find("proposal.id = ?1 and user.id = ?2", proposalId, userId).firstResultOptional();
    }
}
