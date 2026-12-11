package com.bloodlink.service;

import com.bloodlink.dto.AvailabilityUpdateRequest;
import com.bloodlink.dto.DonorProfileRequest;
import com.bloodlink.dto.DonorProfileResponse;
import com.bloodlink.entity.DonorProfile;
import com.bloodlink.entity.User;
import com.bloodlink.enums.BloodGroup;
import com.bloodlink.repository.DonorProfileRepository;
import com.bloodlink.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class DonorProfileService {

    private final DonorProfileRepository donorProfileRepository;
    private final UserRepository userRepository;

    public DonorProfileService(DonorProfileRepository donorProfileRepository,
                               UserRepository userRepository) {
        this.donorProfileRepository = donorProfileRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public Optional<DonorProfileResponse> getProfileByUserEmail(String email) {
        return donorProfileRepository.findByUserEmail(email.trim().toLowerCase())
                .map(DonorProfileResponse::new);
    }

    @Transactional
    public DonorProfileResponse createProfile(String userEmail, DonorProfileRequest request) {
        User user = userRepository.findByEmail(userEmail.trim().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("User not found for email: " + userEmail));

        if (donorProfileRepository.existsByUserId(user.getId())) {
            throw new IllegalStateException("A donor profile already exists for your account. Please update it instead.");
        }

        BloodGroup bloodGroup = BloodGroup.fromString(request.getBloodGroup());

        DonorProfile profile = new DonorProfile(
                user,
                bloodGroup,
                request.getCity().trim(),
                request.getArea().trim(),
                request.getPhone().trim()
        );

        if (request.getLastDonationDate() != null) {
            profile.setLastDonationDate(request.getLastDonationDate());
        }
        if (request.getAvailability() != null) {
            profile.setAvailability(request.getAvailability());
        }
        if (request.getContactConsent() != null) {
            profile.setContactConsent(request.getContactConsent());
        }

        DonorProfile saved = donorProfileRepository.save(profile);
        return new DonorProfileResponse(saved);
    }

    @Transactional
    public DonorProfileResponse updateProfile(String userEmail, DonorProfileRequest request) {
        DonorProfile profile = donorProfileRepository.findByUserEmail(userEmail.trim().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("Donor profile does not exist. Please create one first."));

        BloodGroup bloodGroup = BloodGroup.fromString(request.getBloodGroup());
        profile.setBloodGroup(bloodGroup);
        profile.setCity(request.getCity().trim());
        profile.setArea(request.getArea().trim());
        profile.setPhone(request.getPhone().trim());
        profile.setLastDonationDate(request.getLastDonationDate());

        if (request.getAvailability() != null) {
            profile.setAvailability(request.getAvailability());
        }
        if (request.getContactConsent() != null) {
            profile.setContactConsent(request.getContactConsent());
        }

        DonorProfile updated = donorProfileRepository.save(profile);
        return new DonorProfileResponse(updated);
    }

    @Transactional
    public DonorProfileResponse updateAvailability(String userEmail, AvailabilityUpdateRequest request) {
        DonorProfile profile = donorProfileRepository.findByUserEmail(userEmail.trim().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("Donor profile does not exist for this account."));

        if (request.getAvailability() != null) {
            profile.setAvailability(request.getAvailability());
        }
        if (request.getContactConsent() != null) {
            profile.setContactConsent(request.getContactConsent());
        }

        DonorProfile updated = donorProfileRepository.save(profile);
        return new DonorProfileResponse(updated);
    }
}
