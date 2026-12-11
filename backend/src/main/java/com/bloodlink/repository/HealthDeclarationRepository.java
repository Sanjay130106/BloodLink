package com.bloodlink.repository;

import com.bloodlink.entity.HealthDeclaration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HealthDeclarationRepository extends JpaRepository<HealthDeclaration, Long> {

    Optional<HealthDeclaration> findByDonorProfileId(Long donorProfileId);

    void deleteByDonorProfileId(Long donorProfileId);
}
