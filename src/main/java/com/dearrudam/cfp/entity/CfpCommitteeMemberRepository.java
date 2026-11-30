package com.dearrudam.cfp.entity;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class CfpCommitteeMemberRepository implements PanacheRepositoryBase<CfpCommitteeMember, UUID> {

    static final String LIST_BY_CFP = """
            select member from CfpCommitteeMember member
            join fetch member.user
            where member.cfp.id = :cfpId
            order by member.user.name asc, member.user.id asc
            """;
    static final String COUNT_BY_CFP = "select count(member) from CfpCommitteeMember member where member.cfp.id = :cfpId";

    public List<CfpCommitteeMember> listByCfpIdOrderedByUserName(UUID cfpId) {
        return getEntityManager().createQuery(LIST_BY_CFP, CfpCommitteeMember.class)
                .setParameter("cfpId", cfpId)
                .getResultList();
    }

    public Optional<CfpCommitteeMember> findByCfpIdAndUserId(UUID cfpId, UUID userId) {
        return find("cfp.id = ?1 and user.id = ?2", cfpId, userId).firstResultOptional();
    }

    public long countByCfpId(UUID cfpId) {
        return getEntityManager().createQuery(COUNT_BY_CFP, Long.class)
                .setParameter("cfpId", cfpId)
                .getSingleResult();
    }
}
