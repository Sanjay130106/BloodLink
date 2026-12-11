package com.bloodlink.repository;

import com.bloodlink.entity.DonorProfile;
import com.bloodlink.enums.BloodGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DonorProfileRepository extends JpaRepository<DonorProfile, Long> {

    Optional<DonorProfile> findByUserId(Long userId);

    Optional<DonorProfile> findByUserEmail(String email);

    boolean existsByUserId(Long userId);

    List<DonorProfile> findByBloodGroupAndCityAndAvailabilityTrue(BloodGroup bloodGroup, String city);
}
