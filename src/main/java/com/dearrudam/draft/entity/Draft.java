package com.dearrudam.draft.entity;

import com.dearrudam.user.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "drafts")
public class Draft {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    public User owner;

    @Column(nullable = false)
    public String title;

    @Column(name = "abstract", columnDefinition = "text", nullable = false)
    public String abstractText;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    public Level level;

    @Column(name = "duration_minutes", nullable = false)
    public int durationMinutes;

    @Column(name = "created_at", nullable = false)
    public Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    public Instant updatedAt;

    public enum Level {
        BEGINNER,
        INTERMEDIATE,
        ADVANCED
    }
}
