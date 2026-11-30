package com.dearrudam.evaluation.entity;

import com.dearrudam.proposal.entity.Proposal;
import com.dearrudam.user.entity.User;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "evaluations")
public class Evaluation extends PanacheEntityBase {

    @Id
    public UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "proposal_id", nullable = false)
    public Proposal proposal;

    @ManyToOne(optional = false)
    @JoinColumn(name = "evaluator_id", nullable = false)
    public User evaluator;

    @Column(nullable = false)
    public int score;
}
