-- Migration script to add user_id column to sessions table
-- Run this script if the sessions table already exists without user_id

-- Add user_id column (nullable first to allow existing data)
ALTER TABLE sessions ADD COLUMN user_id BIGINT NULL COMMENT 'Foreign key to users table - identifies who created the session';

-- Update existing sessions to have a default user (you may need to adjust this based on your data)
-- For now, setting to NULL or a default user ID - adjust as needed
-- UPDATE sessions SET user_id = (SELECT id FROM users LIMIT 1) WHERE user_id IS NULL;

-- Make user_id NOT NULL after updating existing records
-- ALTER TABLE sessions MODIFY COLUMN user_id BIGINT NOT NULL;

-- Add foreign key constraint
ALTER TABLE sessions ADD CONSTRAINT fk_sessions_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;

-- Add index for better query performance
CREATE INDEX idx_user_id ON sessions(user_id);

