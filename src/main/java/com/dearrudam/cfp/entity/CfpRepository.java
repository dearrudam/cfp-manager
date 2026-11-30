package com.dearrudam.cfp.entity;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class CfpRepository implements PanacheRepositoryBase<Cfp, UUID> {

    public Optional<Cfp> findByEventId(UUID eventId) {
        return find("event.id", eventId).firstResultOptional();
    }
}
