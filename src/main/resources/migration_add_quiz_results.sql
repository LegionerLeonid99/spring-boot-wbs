-- Migration: Add quiz_results table
-- Description: Stores quiz results and user answers for educational quiz sessions
-- NOTE: This table is now automatically created by JPA/Hibernate (see QuizResult entity)
-- This file is kept for reference only. The table will be created automatically on application startup
-- if spring.jpa.hibernate.ddl-auto=update is set in application.properties

-- Drop table if exists (for clean migration)
DROP TABLE IF EXISTS quiz_results;

-- Table: quiz_results
-- Description: Stores quiz results and user answers for educational quiz sessions
CREATE TABLE quiz_results (
                              id BIGINT PRIMARY KEY AUTO_INCREMENT,
                              session_id BIGINT NOT NULL COMMENT 'Foreign key to sessions table',
                              user_result VARCHAR(20) COMMENT 'User-provided result: COMPLEX or NON-COMPLEX',
                              user_explanation TEXT COMMENT 'User-provided explanation for their result',
                              correct_result VARCHAR(20) COMMENT 'Correct result: COMPLEX or NON-COMPLEX',
                              feedback TEXT COMMENT 'Expert or AI feedback/explanation',
                              is_correct BOOLEAN DEFAULT FALSE COMMENT 'Whether the user result matches the correct result',
                              question_answers_json TEXT COMMENT 'JSON string storing question-answer pairs',
                              created_at DATETIME NOT NULL COMMENT 'Timestamp when quiz result was created',
                              INDEX idx_session_id (session_id),
                              INDEX idx_created_at (created_at),
                              FOREIGN KEY (session_id) REFERENCES sessions(id) ON DELETE CASCADE,
                              UNIQUE KEY unique_session_quiz_result (session_id) COMMENT 'One quiz result per session'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
