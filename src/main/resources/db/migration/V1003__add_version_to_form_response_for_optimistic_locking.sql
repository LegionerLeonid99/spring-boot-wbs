-- ========================================================================
-- Version 3: Add Optimistic Locking Support for FormResponse Concurrent Updates
-- ========================================================================
-- Feature Branch: performance-optimizations
-- Author: Part 2 Performance Assessment Report
-- Date: 2026-04-29
-- ========================================================================

-- Add version column to form_response table for optimistic locking (concurrent updates)
-- Purpose: Prevent data loss during concurrent updates by using @Version annotation
-- This enables optimistic concurrency control where multiple threads can read the same record
-- but only one successful update is allowed based on version comparison
ALTER TABLE form_response ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

-- Create index on version column for faster version-based checks
CREATE INDEX idx_form_response_version ON form_response(version);

-- ========================================================================
-- Rollback script (execute only if needed)
-- ALTER TABLE form_response DROP COLUMN version;
-- DROP INDEX idx_form_response_version ON form_response;
-- ========================================================================
