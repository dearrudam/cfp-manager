package com.dearrudam.draft.entity;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class DraftRepository implements PanacheRepositoryBase<Draft, UUID> {

    static final String PAGE_BY_OWNER = "select d from Draft d where d.owner.id = :ownerId order by d.createdAt desc, d.id desc";
    static final String COUNT_BY_OWNER = "select count(d) from Draft d where d.owner.id = :ownerId";

    public List<Draft> pageByOwner(UUID ownerId, int pageIndex, int size) {
        return getEntityManager().createQuery(PAGE_BY_OWNER, Draft.class)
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
}
