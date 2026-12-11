package com.bloodlink.entity;

import com.bloodlink.enums.VerificationEventType;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "verification_review_history", indexes = {
    @Index(name = "idx_vrh_donor", columnList = "donor_profile_id")
})
public class VerificationReviewHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "donor_profile_id", referencedColumnName = "id", nullable = false)
    private DonorProfile donorProfile;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 20)
    private VerificationEventType eventType;

    @Column(name = "review_reason", length = 500)
    private String reviewReason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_id", referencedColumnName = "id")
    private User actor;

    @Column(name = "actor_role", nullable = false, length = 20)
    private String actorRole;

    @Column(name = "recorded_at", nullable = false, updatable = false)
    private Instant recordedAt;

    public VerificationReviewHistory() {
    }

    public VerificationReviewHistory(DonorProfile donorProfile, VerificationEventType eventType,
                                     String reviewReason, User actor, String actorRole) {
        this.donorProfile = donorProfile;
        this.eventType = eventType;
        this.reviewReason = reviewReason;
        this.actor = actor;
        this.actorRole = actorRole;
    }

    @PrePersist
    protected void onCreate() {
        if (this.recordedAt == null) {
            this.recordedAt = Instant.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public DonorProfile getDonorProfile() {
        return donorProfile;
    }

    public void setDonorProfile(DonorProfile donorProfile) {
        this.donorProfile = donorProfile;
    }

    public VerificationEventType getEventType() {
        return eventType;
    }

    public void setEventType(VerificationEventType eventType) {
        this.eventType = eventType;
    }

    public String getReviewReason() {
        return reviewReason;
    }

    public void setReviewReason(String reviewReason) {
        this.reviewReason = reviewReason;
    }

    public User getActor() {
        return actor;
    }

    public void setActor(User actor) {
        this.actor = actor;
    }

    public String getActorRole() {
        return actorRole;
    }

    public void setActorRole(String actorRole) {
        this.actorRole = actorRole;
    }

    public Instant getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(Instant recordedAt) {
        this.recordedAt = recordedAt;
    }
}
