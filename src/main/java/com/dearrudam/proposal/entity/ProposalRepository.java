package com.dearrudam.proposal.entity;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class ProposalRepository implements PanacheRepositoryBase<Proposal, UUID> {

    static final String PAGE_BY_OWNER = "select p from Proposal p where p.owner.id = :ownerId order by p.createdAt desc, p.id desc";
    static final String COUNT_BY_OWNER = "select count(p) from Proposal p where p.owner.id = :ownerId";

    public List<Proposal> pageByOwner(UUID ownerId, int pageIndex, int size) {
        return getEntityManager().createQuery(PAGE_BY_OWNER, Proposal.class)
                .setParameter("ownerId", ownerId)
                .setFirstResult(pageIndex * size)
                .setMaxResults(size)
                .getResultList();
    }

    public long countByOwner(UUID ownerId) {
        return getEntityManager().createQuery(COUNT_BY_OWNER, Long.class)
                .setParameter("ownerId", ownerId)
                .getSingleResult();
    }

    public long moveSubmittedToEvaluation(UUID cfpId) {
        return getEntityManager().createQuery(
                        "update Proposal p set p.status = :evaluation where p.cfp.id = :cfpId and p.status = :submitted")
                .setParameter("evaluation", ProposalStatus.EVAL)
                .setParameter("cfpId", cfpId)
                .setParameter("submitted", ProposalStatus.SUBMITTED)
                .executeUpdate();
    }
}
