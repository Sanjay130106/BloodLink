package com.bloodlink.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "health_declarations", indexes = {
    @Index(name = "idx_hd_donor", columnList = "donor_profile_id")
})
public class HealthDeclaration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "donor_profile_id", referencedColumnName = "id", nullable = false, unique = true)
    private DonorProfile donorProfile;

    @Column(name = "declared_healthy", nullable = false)
    private boolean declaredHealthy;

    @Column(name = "no_recent_illness", nullable = false)
    private boolean noRecentIllness;

    @Column(name = "no_recent_travel", nullable = false)
    private boolean noRecentTravel;

    @Column(name = "consent_given", nullable = false)
    private boolean consentGiven;

    @Column(name = "declared_at", nullable = false, updatable = false)
    private Instant declaredAt;

    public HealthDeclaration() {
    }

    public HealthDeclaration(DonorProfile donorProfile, boolean declaredHealthy, boolean noRecentIllness, boolean noRecentTravel, boolean consentGiven) {
        this.donorProfile = donorProfile;
        this.declaredHealthy = declaredHealthy;
        this.noRecentIllness = noRecentIllness;
        this.noRecentTravel = noRecentTravel;
        this.consentGiven = consentGiven;
    }

    @PrePersist
    protected void onCreate() {
        if (this.declaredAt == null) {
            this.declaredAt = Instant.now();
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

    public boolean isDeclaredHealthy() {
        return declaredHealthy;
    }

    public void setDeclaredHealthy(boolean declaredHealthy) {
        this.declaredHealthy = declaredHealthy;
    }

    public boolean isNoRecentIllness() {
        return noRecentIllness;
    }

    public void setNoRecentIllness(boolean noRecentIllness) {
        this.noRecentIllness = noRecentIllness;
    }

    public boolean isNoRecentTravel() {
        return noRecentTravel;
    }

    public void setNoRecentTravel(boolean noRecentTravel) {
        this.noRecentTravel = noRecentTravel;
    }

    public boolean isConsentGiven() {
        return consentGiven;
    }

    public void setConsentGiven(boolean consentGiven) {
        this.consentGiven = consentGiven;
    }

    public Instant getDeclaredAt() {
        return declaredAt;
    }

    public void setDeclaredAt(Instant declaredAt) {
        this.declaredAt = declaredAt;
    }
}
