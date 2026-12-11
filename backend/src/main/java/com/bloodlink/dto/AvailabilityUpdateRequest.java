package com.bloodlink.dto;

public class AvailabilityUpdateRequest {

    private Boolean availability;
    private Boolean contactConsent;

    public AvailabilityUpdateRequest() {
    }

    public AvailabilityUpdateRequest(Boolean availability, Boolean contactConsent) {
        this.availability = availability;
        this.contactConsent = contactConsent;
    }

    public Boolean getAvailability() {
        return availability;
    }

    public void setAvailability(Boolean availability) {
        this.availability = availability;
    }

    public Boolean getContactConsent() {
        return contactConsent;
    }

    public void setContactConsent(Boolean contactConsent) {
        this.contactConsent = contactConsent;
    }
}
