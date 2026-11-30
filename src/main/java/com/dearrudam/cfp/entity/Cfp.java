package com.dearrudam.cfp.entity;

import com.dearrudam.event.entity.Event;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.DynamicUpdate;
import java.time.Instant;
import java.util.UUID;

@Entity
@DynamicUpdate
@Table(name = "cfps")
public class Cfp extends PanacheEntityBase {

    @Id
    public UUID id;

    @OneToOne(optional = false)
    @JoinColumn(name = "event_id", nullable = false, unique = true)
    public Event event;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    public CfpStatus status;

    @Column(name = "submission_deadline", nullable = false)
    public Instant submissionDeadline;

    @Column(name = "opened_at")
    public Instant openedAt;

    @Column(name = "closed_at")
    public Instant closedAt;

    public boolean deadlinePassedAt(Instant instant) {
        return instant.isAfter(submissionDeadline);
    }

    public boolean acceptsSubmissionsAt(Instant instant) {
        return status == CfpStatus.OPEN && !deadlinePassedAt(instant);
    }
}
