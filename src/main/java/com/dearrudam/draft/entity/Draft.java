package com.dearrudam.draft.entity;

import com.dearrudam.user.entity.User;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "drafts")
public class Draft extends PanacheEntityBase {

    @Id
    public UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    public User owner;

    @Column(nullable = false, length = 255)
    public String title;

    @Column(name = "abstract", nullable = false, columnDefinition = "text")
    public String abstractText;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    public Level level;

    @Column(name = "duration_minutes", nullable = false)
    public int durationMinutes;

    @Column(name = "created_at", nullable = false)
    public Instant createdAt;

    public enum Level {
        BEGINNER,
        INTERMEDIATE,
        ADVANCED
    }
}
