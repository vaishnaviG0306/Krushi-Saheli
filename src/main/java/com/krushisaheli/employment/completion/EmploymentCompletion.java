
package com.krushisaheli.employment.completion;

import com.krushisaheli.employment.application.JobApplication;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "employment_completions",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_completion_application",
                        columnNames = "application_id"
                )
        },
        indexes = {
                @Index(name = "idx_completion_status", columnList = "status")
        }
)
public class EmploymentCompletion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", nullable = false, unique = true)
    private JobApplication application;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EmploymentCompletionStatus status =
            EmploymentCompletionStatus.IN_PROGRESS;

    private LocalDateTime farmerConfirmedAt;

    private LocalDateTime workerConfirmedAt;

    private LocalDateTime completedAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public EmploymentCompletion() {
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public JobApplication getApplication() {
        return application;
    }

    public void setApplication(JobApplication application) {
        this.application = application;
    }

    public EmploymentCompletionStatus getStatus() {
        return status;
    }

    public void setStatus(EmploymentCompletionStatus status) {
        this.status = status;
    }

    public LocalDateTime getFarmerConfirmedAt() {
        return farmerConfirmedAt;
    }

    public void setFarmerConfirmedAt(LocalDateTime farmerConfirmedAt) {
        this.farmerConfirmedAt = farmerConfirmedAt;
    }

    public LocalDateTime getWorkerConfirmedAt() {
        return workerConfirmedAt;
    }

    public void setWorkerConfirmedAt(LocalDateTime workerConfirmedAt) {
        this.workerConfirmedAt = workerConfirmedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
