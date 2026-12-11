package com.bloodlink.controller;

import com.bloodlink.dto.AvailabilityUpdateRequest;
import com.bloodlink.dto.DonorProfileRequest;
import com.bloodlink.dto.DonorProfileResponse;
import com.bloodlink.service.DonorProfileService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/donor-profile")
public class DonorProfileController {

    private final DonorProfileService donorProfileService;

    public DonorProfileController(DonorProfileService donorProfileService) {
        this.donorProfileService = donorProfileService;
    }

    @GetMapping("/me")
    public ResponseEntity<?> getMyProfile(Authentication authentication) {
        Optional<DonorProfileResponse> profile = donorProfileService.getProfileByUserEmail(authentication.getName());
        if (profile.isPresent()) {
            return ResponseEntity.ok(profile.get());
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("exists", false, "message", "No donor profile found for this account"));
    }

    @PostMapping
    public ResponseEntity<DonorProfileResponse> createProfile(
            @Valid @RequestBody DonorProfileRequest request,
            Authentication authentication) {
        DonorProfileResponse response = donorProfileService.createProfile(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping
    public ResponseEntity<DonorProfileResponse> updateProfile(
            @Valid @RequestBody DonorProfileRequest request,
            Authentication authentication) {
        DonorProfileResponse response = donorProfileService.updateProfile(authentication.getName(), request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/availability")
    public ResponseEntity<DonorProfileResponse> updateAvailability(
            @RequestBody AvailabilityUpdateRequest request,
            Authentication authentication) {
        DonorProfileResponse response = donorProfileService.updateAvailability(authentication.getName(), request);
        return ResponseEntity.ok(response);
    }
}
