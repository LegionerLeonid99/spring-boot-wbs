-- ========================================================================
-- Version 3: Add Optimistic Locking and Form Performance Indexes
-- ========================================================================
-- Feature Branch: feature/performance-optimizations
-- Purpose: Resolve form response concurrency issues under concurrent load
-- Author: Performance Assessment Report Part 2
-- Date: 2026-04-28
-- ========================================================================

-- Add version column for optimistic locking to prevent concurrent update conflicts
-- Pattern: UPDATE form_response SET ... WHERE id = ? AND version = ?
-- This ensures only one process can successfully update a form response at a time
ALTER TABLE form_response ADD COLUMN version INT DEFAULT 0 NOT NULL COMMENT 'Optimistic locking version for concurrent form updates';

-- ========================================================================
-- Form Performance Indexes for Concurrent Draft Operations
-- ========================================================================

-- Composite index for patient-based draft loading with timestamp ordering
-- Supports query: SELECT * FROM form_response WHERE patient_id = ? ORDER BY updated_at DESC LIMIT 1
-- Critical for fast draft retrieval under concurrent access from multiple users
CREATE INDEX idx_form_response_patient_updated
ON form_response(patient_id, updated_at);

-- Index covering common filter patterns in form operations
-- Optimizes queries filtering by status and form_id combinations
CREATE INDEX idx_form_response_status_formid
ON form_response(status, form_id);

-- ========================================================================
-- Verification Queries (for testing in database console)
-- ========================================================================

-- Check if version column was added successfully
SELECT column_name, data_type, is_nullable, column_default
FROM information_schema.columns
WHERE table_name = 'form_response'
  AND column_name = 'version';

-- Verify indexes exist on form_response
SELECT
    index_name,
    non_unique,
    column_name,
    seq_in_index
FROM information_schema.statistics
WHERE table_name = 'form_response'
ORDER BY table_name, index_name, seq_in_index;

-- Test optimistic locking scenario: Attempt concurrent updates should fail with version mismatch
-- This simulates two users trying to save answers to the same form response simultaneously:
-- UPDATE form_response
-- SET status = ?, updated_at = NOW(), version = version + 1
-- WHERE id = ? AND version = ?;

-- ========================================================================
-- Rollback script (execute only if changes cause issues)
-- ========================================================================
-- DROP INDEX idx_form_response_patient_updated ON form_response;
-- DROP INDEX idx_form_response_status_formid ON form_response;
-- ALTER TABLE form_response DROP COLUMN version;
-- ========================================================================
