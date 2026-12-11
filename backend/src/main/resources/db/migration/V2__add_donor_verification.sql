-- V2: Donor Verification Schema for BloodLink Phase 3
-- Non-destructive: ALTER TABLE and CREATE TABLE IF NOT EXISTS.
-- Preserves all existing user and donor profile records.

-- 1. Alter donor_profiles to add verification lifecycle columns
ALTER TABLE donor_profiles
    ADD COLUMN verification_status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    ADD COLUMN review_reason VARCHAR(500) NULL,
    ADD COLUMN reviewed_by BIGINT NULL,
    ADD COLUMN reviewed_at TIMESTAMP NULL,
    ADD CONSTRAINT fk_dp_reviewed_by FOREIGN KEY (reviewed_by) REFERENCES users (id) ON DELETE SET NULL;

-- 2. Health declarations table (1 active declaration per donor profile)
CREATE TABLE IF NOT EXISTS health_declarations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    donor_profile_id BIGINT NOT NULL,
    declared_healthy BOOLEAN NOT NULL,
    no_recent_illness BOOLEAN NOT NULL,
    no_recent_travel BOOLEAN NOT NULL,
    consent_given BOOLEAN NOT NULL,
    declared_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_hd_donor_profile FOREIGN KEY (donor_profile_id) REFERENCES donor_profiles (id) ON DELETE CASCADE,
    CONSTRAINT uk_hd_donor_profile UNIQUE (donor_profile_id),
    INDEX idx_hd_donor (donor_profile_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Verification documents table (stored privately as BLOB)
-- Document types: IDENTITY_PROOF, BLOOD_GROUP_PROOF
CREATE TABLE IF NOT EXISTS verification_documents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    donor_profile_id BIGINT NOT NULL,
    document_type VARCHAR(50) NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    original_name VARCHAR(255) NOT NULL,
    mime_type VARCHAR(100) NOT NULL,
    file_size BIGINT NOT NULL,
    file_data LONGBLOB NOT NULL,
    uploaded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_vd_donor_profile FOREIGN KEY (donor_profile_id) REFERENCES donor_profiles (id) ON DELETE CASCADE,
    INDEX idx_vd_donor (donor_profile_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Review and action history audit trail (append-only)
-- Event types: SUBMITTED, APPROVED, REJECTED, RESUBMITTED
-- Actor roles: ROLE_ADMIN, ROLE_DONOR
CREATE TABLE IF NOT EXISTS verification_review_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    donor_profile_id BIGINT NOT NULL,
    event_type VARCHAR(20) NOT NULL,
    review_reason VARCHAR(500) NULL,
    actor_id BIGINT NULL,
    actor_role VARCHAR(20) NOT NULL,
    recorded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_vrh_donor_profile FOREIGN KEY (donor_profile_id) REFERENCES donor_profiles (id) ON DELETE CASCADE,
    CONSTRAINT fk_vrh_actor FOREIGN KEY (actor_id) REFERENCES users (id) ON DELETE SET NULL,
    INDEX idx_vrh_donor (donor_profile_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
