package com.bloodlink.repository;

import com.bloodlink.entity.VerificationDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VerificationDocumentRepository extends JpaRepository<VerificationDocument, Long> {

    List<VerificationDocument> findByDonorProfileId(Long donorProfileId);

    long countByDonorProfileIdAndDocumentType(Long donorProfileId, String documentType);

    void deleteByDonorProfileId(Long donorProfileId);
}
