
package com.krushisaheli.skills.entity;

import com.krushisaheli.identity.entity.User;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "worker_skills",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_worker_skill",
                        columnNames = {"worker_id", "skill_id"}
                )
        },
        indexes = {
                @Index(name = "idx_worker_skill_worker", columnList = "worker_id"),
                @Index(name = "idx_worker_skill_skill", columnList = "skill_id")
        }
)
public class WorkerSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "worker_id", nullable = false)
    private User worker;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public WorkerSkill() {
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public User getWorker() {
        return worker;
    }

    public void setWorker(User worker) {
        this.worker = worker;
    }

    public Skill getSkill() {
        return skill;
    }

    public void setSkill(Skill skill) {
        this.skill = skill;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
