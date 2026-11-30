package com.dearrudam.user.entity;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class UserRepository implements PanacheRepositoryBase<User, UUID> {

    static final String USER_BY_ROLE = "select u from User u join u.roles r where r = :role";
    static final String COUNT_BY_ROLE = "select count(u) from User u join u.roles r where r = :role";
    static final String EXCLUDED_EMAIL = " and u.email <> :excludedEmail";
    static final String ORDER_BY_NAME = " order by u.name asc, u.id asc";

    public Optional<User> findByEmail(String email) {
        return find("email", email).firstResultOptional();
    }

    public List<User> pageByRole(Role role, String excludedEmail, int pageIndex, int size) {
        var jpql = USER_BY_ROLE + (excludedEmail == null ? "" : EXCLUDED_EMAIL) + ORDER_BY_NAME;
        var query = getEntityManager().createQuery(jpql, User.class)
                .setParameter("role", role)
                .setFirstResult(pageIndex * size)
                .setMaxResults(size);
        if (excludedEmail != null) {
            query.setParameter("excludedEmail", excludedEmail);
        }
        return query.getResultList();
    }

    public long countByRole(Role role, String excludedEmail) {
        var jpql = COUNT_BY_ROLE + (excludedEmail == null ? "" : EXCLUDED_EMAIL);
        var query = getEntityManager().createQuery(jpql, Long.class)
                .setParameter("role", role);
        if (excludedEmail != null) {
            query.setParameter("excludedEmail", excludedEmail);
        }
        return query.getSingleResult();
    }
}
