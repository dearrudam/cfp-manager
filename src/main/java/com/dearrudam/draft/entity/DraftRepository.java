package com.dearrudam.draft.entity;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class DraftRepository implements PanacheRepository<Draft> {

    public List<Draft> findByOwnerEmail(String ownerEmail) {
        return find("select d from Draft d join fetch d.owner where d.owner.email = ?1 order by d.createdAt desc, d.id desc",
                ownerEmail).list();
    }

    public Optional<Draft> findByIdWithOwner(long id) {
        return find("select d from Draft d join fetch d.owner where d.id = ?1", id).firstResultOptional();
    }
}
