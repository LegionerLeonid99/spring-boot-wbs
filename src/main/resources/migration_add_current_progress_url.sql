-- Migration script to add current_progress_url column to sessions table
-- This column stores the URL where the user can continue/resume their session

-- Add current_progress_url column (nullable)
ALTER TABLE sessions ADD COLUMN current_progress_url VARCHAR(500) NULL COMMENT 'URL to continue/resume the session (e.g., quiz page URL)';

