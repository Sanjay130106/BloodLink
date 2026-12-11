package com.bloodlink.repository;

import com.bloodlink.entity.VerificationReviewHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VerificationReviewHistoryRepository extends JpaRepository<VerificationReviewHistory, Long> {

    List<VerificationReviewHistory> findByDonorProfileIdOrderByRecordedAtDesc(Long donorProfileId);
}
