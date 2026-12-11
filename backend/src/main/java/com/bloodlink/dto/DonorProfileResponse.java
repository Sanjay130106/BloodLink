package com.bloodlink.dto;

import com.bloodlink.entity.DonorProfile;

import java.time.Instant;
import java.time.LocalDate;

public class DonorProfileResponse {

    private Long id;
    private Long userId;
    private String userName;
    private String userEmail;
    private String bloodGroup;
    private String city;
    private String area;
    private String phone;
    private LocalDate lastDonationDate;
    private boolean availability;
    private boolean contactConsent;
    private String verificationStatus;
    private String reviewReason;
    private Instant createdAt;
    private Instant updatedAt;

    public DonorProfileResponse() {
    }

    public DonorProfileResponse(DonorProfile profile) {
        if (profile != null) {
            this.id = profile.getId();
            if (profile.getUser() != null) {
                this.userId = profile.getUser().getId();
                this.userName = profile.getUser().getFullName();
                this.userEmail = profile.getUser().getEmail();
            }
            this.bloodGroup = profile.getBloodGroup() != null ? profile.getBloodGroup().getLabel() : null;
            this.city = profile.getCity();
            this.area = profile.getArea();
            this.phone = profile.getPhone();
            this.lastDonationDate = profile.getLastDonationDate();
            this.availability = profile.isAvailability();
            this.contactConsent = profile.isContactConsent();
            this.verificationStatus = profile.getVerificationStatus() != null ? profile.getVerificationStatus().name() : null;
            this.reviewReason = profile.getReviewReason();
            this.createdAt = profile.getCreatedAt();
            this.updatedAt = profile.getUpdatedAt();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public LocalDate getLastDonationDate() {
        return lastDonationDate;
    }

    public void setLastDonationDate(LocalDate lastDonationDate) {
        this.lastDonationDate = lastDonationDate;
    }

    public boolean isAvailability() {
        return availability;
    }

    public void setAvailability(boolean availability) {
        this.availability = availability;
    }

    public boolean isContactConsent() {
        return contactConsent;
    }

    public void setContactConsent(boolean contactConsent) {
        this.contactConsent = contactConsent;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getVerificationStatus() {
        return verificationStatus;
    }

    public void setVerificationStatus(String verificationStatus) {
        this.verificationStatus = verificationStatus;
    }

    public String getReviewReason() {
        return reviewReason;
    }

    public void setReviewReason(String reviewReason) {
        this.reviewReason = reviewReason;
    }
}
