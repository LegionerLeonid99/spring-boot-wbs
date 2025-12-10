-- Questionnaire Module Database Schema
-- This schema defines all tables for the questionnaire module
-- Entities: Question, Answer, Session, SessionAnswer

-- Drop existing tables if they exist (in reverse order of dependencies)
DROP TABLE IF EXISTS scenario_feedback;
DROP TABLE IF EXISTS scenario_answers;
DROP TABLE IF EXISTS scenario_questions;
DROP TABLE IF EXISTS scenarios;
DROP TABLE IF EXISTS session_answers;
DROP TABLE IF EXISTS answers;
DROP TABLE IF EXISTS questions;
DROP TABLE IF EXISTS sessions;



-- Table: sessions
-- Description: Stores questionnaire sessions (patient cases or educational)
CREATE TABLE sessions (
                          id BIGINT PRIMARY KEY AUTO_INCREMENT,
                          session_type VARCHAR(50) NOT NULL COMMENT 'PATIENT_CASE or EDUCATIONAL',
                          user_id BIGINT NOT NULL COMMENT 'Foreign key to users table - identifies who created the session',
                          created_at DATETIME NOT NULL COMMENT 'Timestamp when session was created',
                          updated_at DATETIME COMMENT 'Timestamp when session was last updated',
                          is_completed BOOLEAN DEFAULT FALSE COMMENT 'Whether the session has been completed',
                          initial_weight BIGINT COMMENT 'Initial complexity weight before questionnaire',
                          education_mode VARCHAR(20) COMMENT 'Education mode: generate, quiz, or test (only for EDUCATIONAL sessions)',
                          education_category VARCHAR(50) COMMENT 'Category for educational sessions (ABO, Rh, etc.)',
                          education_scenario_id BIGINT COMMENT 'Scenario ID for educational sessions (if admin scenario selected)',
                          INDEX idx_session_type (session_type),
                          INDEX idx_user_id (user_id),
                          INDEX idx_created_at (created_at),
                          INDEX idx_is_completed (is_completed),
                          FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: questions
-- Description: Stores questionnaire questions with category, suggestions, and metadata
CREATE TABLE questions (
                           id BIGINT PRIMARY KEY AUTO_INCREMENT,
                           text VARCHAR(1000) NOT NULL COMMENT 'The question text',
                           is_first_question BOOLEAN NOT NULL DEFAULT FALSE COMMENT 'Whether this is a starting question',
                           suggestion VARCHAR(2000) COMMENT 'Suggestion text for the question',
                           category VARCHAR(50) COMMENT 'Question category: ABO, Rh, Antibody ID, Autoantibody ID, Crossmatch',
                           information_point VARCHAR(2000) COMMENT 'Information to display after certain answers',
                           image_path VARCHAR(500) COMMENT 'Path to uploaded image for the question',
                           INDEX idx_category (category),
                           INDEX idx_is_first_question (is_first_question)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- Table: answers
-- Description: Stores answer options for questions with navigation and weight information
CREATE TABLE answers (
                         id BIGINT PRIMARY KEY AUTO_INCREMENT,
                         question_id BIGINT NOT NULL COMMENT 'Foreign key to questions table',
                         next_question_id BIGINT COMMENT 'Foreign key to questions table - next question to show',
                         text VARCHAR(500) NOT NULL COMMENT 'The answer text',
                         weight BIGINT COMMENT 'Complexity weight for this answer (can be 0, null, or any value)',
                         end_message VARCHAR(500) COMMENT 'Message to display when this answer ends the questionnaire',
                         INDEX idx_question_id (question_id),
                         INDEX idx_next_question_id (next_question_id),
                         FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE,
                         FOREIGN KEY (next_question_id) REFERENCES questions(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- Table: session_answers
-- Description: Stores answers selected by users during questionnaire sessions
CREATE TABLE session_answers (
                                 id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                 session_id BIGINT NOT NULL COMMENT 'Foreign key to sessions table',
                                 question_id BIGINT NOT NULL COMMENT 'Foreign key to questions table',
                                 answer_id BIGINT NOT NULL COMMENT 'Foreign key to answers table',
                                 answered_at DATETIME NOT NULL COMMENT 'Timestamp when the answer was selected',
                                 INDEX idx_session_id (session_id),
                                 INDEX idx_question_id (question_id),
                                 INDEX idx_answer_id (answer_id),
                                 INDEX idx_answered_at (answered_at),
                                 FOREIGN KEY (session_id) REFERENCES sessions(id) ON DELETE CASCADE,
                                 FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE,
                                 FOREIGN KEY (answer_id) REFERENCES answers(id) ON DELETE CASCADE,
                                 UNIQUE KEY unique_session_question (session_id, question_id) COMMENT 'One answer per question per session'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: scenarios
-- Description: Stores admin-created educational scenarios
CREATE TABLE scenarios (
                           id BIGINT PRIMARY KEY AUTO_INCREMENT,
                           title VARCHAR(500) NOT NULL COMMENT 'Scenario title',
                           category VARCHAR(50) NOT NULL COMMENT 'Category: ABO, Rh, Antibody ID, Autoantibody ID, Crossmatch',
                           scenario_text TEXT NOT NULL COMMENT 'The scenario description/text',
                           is_published BOOLEAN DEFAULT FALSE COMMENT 'Whether the scenario is published and visible to staff',
                           complexity_result VARCHAR(20) COMMENT 'COMPLEX or NON-COMPLEX',
                           overall_feedback TEXT COMMENT 'Overall explanation/feedback for the scenario',
                           created_at DATETIME NOT NULL COMMENT 'Timestamp when scenario was created',
                           updated_at DATETIME COMMENT 'Timestamp when scenario was last updated',
                           INDEX idx_category (category),
                           INDEX idx_is_published (is_published),
                           INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: scenario_questions
-- Description: Links questions to scenarios (many-to-many relationship)
CREATE TABLE scenario_questions (
                                    id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                    scenario_id BIGINT NOT NULL COMMENT 'Foreign key to scenarios table',
                                    question_id BIGINT NOT NULL COMMENT 'Foreign key to questions table',
                                    order_index INT NOT NULL COMMENT 'Order of question in the scenario',
                                    INDEX idx_scenario_id (scenario_id),
                                    INDEX idx_question_id (question_id),
                                    FOREIGN KEY (scenario_id) REFERENCES scenarios(id) ON DELETE CASCADE,
                                    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE,
                                    UNIQUE KEY unique_scenario_question (scenario_id, question_id) COMMENT 'One question per scenario'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: scenario_answers
-- Description: Stores the correct/preferred answers for each question in a scenario
CREATE TABLE scenario_answers (
                                  id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                  scenario_id BIGINT NOT NULL COMMENT 'Foreign key to scenarios table',
                                  question_id BIGINT NOT NULL COMMENT 'Foreign key to questions table',
                                  answer_id BIGINT NOT NULL COMMENT 'Foreign key to answers table - the correct answer',
                                  INDEX idx_scenario_id (scenario_id),
                                  INDEX idx_question_id (question_id),
                                  INDEX idx_answer_id (answer_id),
                                  FOREIGN KEY (scenario_id) REFERENCES scenarios(id) ON DELETE CASCADE,
                                  FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE,
                                  FOREIGN KEY (answer_id) REFERENCES answers(id) ON DELETE CASCADE,
                                  UNIQUE KEY unique_scenario_question_answer (scenario_id, question_id) COMMENT 'One answer per question per scenario'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: scenario_feedback
-- Description: Stores feedback text for each answer in a scenario
CREATE TABLE scenario_feedback (
                                   id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                   scenario_id BIGINT NOT NULL COMMENT 'Foreign key to scenarios table',
                                   question_id BIGINT NOT NULL COMMENT 'Foreign key to questions table',
                                   answer_id BIGINT NOT NULL COMMENT 'Foreign key to answers table',
                                   feedback_text TEXT NOT NULL COMMENT 'Feedback explaining why this answer is correct/incorrect',
                                   INDEX idx_scenario_id (scenario_id),
                                   INDEX idx_question_id (question_id),
                                   INDEX idx_answer_id (answer_id),
                                   FOREIGN KEY (scenario_id) REFERENCES scenarios(id) ON DELETE CASCADE,
                                   FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE,
                                   FOREIGN KEY (answer_id) REFERENCES answers(id) ON DELETE CASCADE,
                                   UNIQUE KEY unique_scenario_question_answer_feedback (scenario_id, question_id, answer_id) COMMENT 'One feedback per answer per question per scenario'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- Schema Summary (for anyone that needs to understand it)
-- Relationships:
--   1. Question (1) -> (Many) Answer
--   2. Answer (Many) -> (1) Question (via question_id)
--   3. Answer (Many) -> (1) Question (via next_question_id) - nullable
--   4. Session (1) -> (Many) SessionAnswer
--   5. Question (1) -> (Many) SessionAnswer
--   6. Answer (1) -> (Many) SessionAnswer
--   7. Scenario (1) -> (Many) ScenarioQuestion
--   8. Question (1) -> (Many) ScenarioQuestion
--   9. Scenario (1) -> (Many) ScenarioAnswer
--   10. Question (1) -> (Many) ScenarioAnswer
--   11. Answer (1) -> (Many) ScenarioAnswer
--   12. Scenario (1) -> (Many) ScenarioFeedback
--   13. Question (1) -> (Many) ScenarioFeedback
--   14. Answer (1) -> (Many) ScenarioFeedback
--
-- Key Features:
--   - Questions can have multiple answers
--   - Answers can navigate to next questions (nullable)
--   - Answers have weights for complexity calculation
--   - Sessions track user progress through questionnaires
--   - SessionAnswers record user selections with timestamps
--   - One answer per question per session (enforced by unique constraint)
--   - Scenarios are admin-created educational content
--   - Scenarios link to questions and specify correct answers
--   - Feedback provides explanations for each answer in a scenario


