package com.bloodlink.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class DonorProfileRequest {

    @NotBlank(message = "Blood group is required")
    private String bloodGroup; // "A+", "O-", etc.

    @NotBlank(message = "City is required")
    @Size(max = 100, message = "City cannot exceed 100 characters")
    private String city;

    @NotBlank(message = "Area is required")
    @Size(max = 100, message = "Area cannot exceed 100 characters")
    private String area;

    @NotBlank(message = "Phone number is required")
    @Size(max = 20, message = "Phone number cannot exceed 20 characters")
    private String phone;

    private LocalDate lastDonationDate;

    private Boolean availability = true;

    private Boolean contactConsent = true;

    public DonorProfileRequest() {
    }

    public DonorProfileRequest(String bloodGroup, String city, String area, String phone, LocalDate lastDonationDate, Boolean availability, Boolean contactConsent) {
        this.bloodGroup = bloodGroup;
        this.city = city;
        this.area = area;
        this.phone = phone;
        this.lastDonationDate = lastDonationDate;
        this.availability = availability != null ? availability : true;
        this.contactConsent = contactConsent != null ? contactConsent : true;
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
