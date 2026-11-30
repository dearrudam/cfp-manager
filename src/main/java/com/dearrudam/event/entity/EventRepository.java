package com.dearrudam.event.entity;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class EventRepository implements PanacheRepositoryBase<Event, UUID> {

    static final String ORDER_BY_START = "order by startAt asc, id asc";

    public List<Event> pageByStart(int pageIndex, int size) {
        return find(ORDER_BY_START).page(Page.of(pageIndex, size)).list();
    }
}
