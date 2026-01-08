-- ========================================================================
-- Complete Database Schema for WBS Application
-- Use this file to set up the database on your Kali Linux VM with MariaDB
-- ========================================================================

-- Create and select database
CREATE DATABASE IF NOT EXISTS wbs_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE wbs_db;

-- ========================================================================
-- STEP 1: DROP ALL EXISTING TABLES (in correct order due to foreign keys)
-- ========================================================================

-- Form related tables
DROP TABLE IF EXISTS form_answer_options;
DROP TABLE IF EXISTS form_answer;
DROP TABLE IF EXISTS form_response;
DROP TABLE IF EXISTS form_questions;

-- Questionnaire related tables (session module)
DROP TABLE IF EXISTS quiz_results;
DROP TABLE IF EXISTS scenario_feedback;
DROP TABLE IF EXISTS scenario_answers;
DROP TABLE IF EXISTS scenario_questions;
DROP TABLE IF EXISTS session_answers;
DROP TABLE IF EXISTS scenarios;
DROP TABLE IF EXISTS answers;
DROP TABLE IF EXISTS questions;
DROP TABLE IF EXISTS sessions;

-- Analytics related tables
DROP TABLE IF EXISTS results;
DROP TABLE IF EXISTS locations;
DROP TABLE IF EXISTS questionnaire_sessions;

-- Legacy questionnaire tables
DROP TABLE IF EXISTS question_categories;

-- User management tables
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS hospitals;

-- ========================================================================
-- STEP 2: CREATE BASE TABLES (no foreign key dependencies)
-- ========================================================================

-- Hospitals table
CREATE TABLE hospitals (
                           id BIGINT PRIMARY KEY AUTO_INCREMENT,
                           name VARCHAR(255) NOT NULL,
                           location VARCHAR(255) NOT NULL,
                           contact_info VARCHAR(255) NOT NULL,
                           active BOOLEAN NOT NULL DEFAULT TRUE,
                           created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                           updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Users table
CREATE TABLE users (
                       id BIGINT PRIMARY KEY AUTO_INCREMENT,
                       username VARCHAR(255) NOT NULL UNIQUE,
                       password VARCHAR(255) NOT NULL,
                       role VARCHAR(50) NOT NULL COMMENT 'SENIOR_STAFF, ADMIN, or STAFF',
                       hospital_id BIGINT,
                       FOREIGN KEY (hospital_id) REFERENCES hospitals(id) ON DELETE SET NULL,
                       INDEX idx_username (username),
                       INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Locations table (for analytics)
CREATE TABLE locations (
                           id BIGINT PRIMARY KEY AUTO_INCREMENT,
                           latitude DOUBLE,
                           longitude DOUBLE,
                           description TEXT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ========================================================================
-- STEP 3: CREATE FORM TABLES
-- ========================================================================

-- Form questions table
CREATE TABLE form_questions (
                                id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                form_id BIGINT NOT NULL,
                                text VARCHAR(1024) NOT NULL,
                                order_index INT NOT NULL,
                                required BOOLEAN NOT NULL DEFAULT FALSE,
                                type VARCHAR(50) NOT NULL,
                                options JSON NULL COMMENT 'JSON array of options for MULTIPLE_CHOICE, CHECKBOX, RADIO_BUTTON types',
                                INDEX idx_form_id (form_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Form response table
CREATE TABLE form_response (
                               id BIGINT PRIMARY KEY AUTO_INCREMENT,
                               form_id BIGINT NOT NULL,
                               patient_id BIGINT NOT NULL,
                               status VARCHAR(20) NOT NULL COMMENT 'DRAFT or SUBMITTED',
                               created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
                               updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP NOT NULL,
                               INDEX idx_form_id (form_id),
                               INDEX idx_patient_id (patient_id),
                               INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Form answer table
CREATE TABLE form_answer (
                             id BIGINT PRIMARY KEY AUTO_INCREMENT,
                             form_response_id BIGINT NOT NULL,
                             question_id BIGINT NOT NULL,
                             value VARCHAR(2048) COMMENT 'The answer text or selected option',
                             created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
                             INDEX idx_form_response_id (form_response_id),
                             INDEX idx_question_id (question_id),
                             FOREIGN KEY (form_response_id) REFERENCES form_response(id) ON DELETE CASCADE,
                             FOREIGN KEY (question_id) REFERENCES form_questions(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Form answer options table
CREATE TABLE form_answer_options (
                                     id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                     question_id BIGINT NOT NULL,
                                     option_text VARCHAR(500) NOT NULL,
                                     weight BIGINT DEFAULT 0 COMMENT 'Weight to add to initial complexity score',
                                     INDEX idx_question_id (question_id),
                                     FOREIGN KEY (question_id) REFERENCES form_questions(id) ON DELETE CASCADE,
                                     UNIQUE KEY unique_question_option (question_id, option_text)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ========================================================================
-- STEP 4: CREATE QUESTIONNAIRE MODULE TABLES
-- ========================================================================

-- Sessions table
CREATE TABLE sessions (
                          id BIGINT PRIMARY KEY AUTO_INCREMENT,
                          session_type VARCHAR(50) NOT NULL COMMENT 'PATIENT_CASE or EDUCATIONAL',
                          user_id BIGINT NOT NULL COMMENT 'Foreign key to users table - identifies who created the session',
                          created_at DATETIME NOT NULL,
                          updated_at DATETIME,
                          is_completed BOOLEAN DEFAULT FALSE COMMENT 'Whether the session has been completed',
                          initial_weight BIGINT COMMENT 'Initial complexity weight before questionnaire',
                          education_mode VARCHAR(20) COMMENT 'Education mode: generate, quiz, or test (only for EDUCATIONAL sessions)',
                          education_category VARCHAR(50) COMMENT 'Category for educational sessions (ABO, Rh, etc.)',
                          education_scenario_id BIGINT COMMENT 'Scenario ID for educational sessions (if admin scenario selected)',
                          current_progress_url VARCHAR(500) COMMENT 'URL to continue/resume the session (e.g., quiz page URL)',
                          INDEX idx_session_type (session_type),
                          INDEX idx_user_id (user_id),
                          INDEX idx_created_at (created_at),
                          INDEX idx_is_completed (is_completed),
                          FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Questions table (questionnaire module)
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

-- Answers table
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

-- Session answers table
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
                                 UNIQUE KEY unique_session_question (session_id, question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Scenarios table
CREATE TABLE scenarios (
                           id BIGINT PRIMARY KEY AUTO_INCREMENT,
                           title VARCHAR(500) NOT NULL COMMENT 'Scenario title',
                           category VARCHAR(50) NOT NULL COMMENT 'Category: ABO, Rh, Antibody ID, Autoantibody ID, Crossmatch',
                           scenario_text TEXT NOT NULL COMMENT 'The scenario description/text',
                           is_published BOOLEAN DEFAULT FALSE COMMENT 'Whether the scenario is published and visible to staff',
                           complexity_result VARCHAR(20) COMMENT 'COMPLEX or NON-COMPLEX',
                           overall_feedback TEXT COMMENT 'Overall explanation/feedback for the scenario',
                           created_at DATETIME NOT NULL,
                           updated_at DATETIME,
                           INDEX idx_category (category),
                           INDEX idx_is_published (is_published),
                           INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Scenario questions table
CREATE TABLE scenario_questions (
                                    id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                    scenario_id BIGINT NOT NULL COMMENT 'Foreign key to scenarios table',
                                    question_id BIGINT NOT NULL COMMENT 'Foreign key to questions table',
                                    order_index INT NOT NULL COMMENT 'Order of question in the scenario',
                                    INDEX idx_scenario_id (scenario_id),
                                    INDEX idx_question_id (question_id),
                                    FOREIGN KEY (scenario_id) REFERENCES scenarios(id) ON DELETE CASCADE,
                                    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE,
                                    UNIQUE KEY unique_scenario_question (scenario_id, question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Scenario answers table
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
                                  UNIQUE KEY unique_scenario_question_answer (scenario_id, question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Scenario feedback table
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
                                   UNIQUE KEY unique_scenario_question_answer_feedback (scenario_id, question_id, answer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Quiz results table
CREATE TABLE quiz_results (
                              id BIGINT PRIMARY KEY AUTO_INCREMENT,
                              session_id BIGINT NOT NULL COMMENT 'Foreign key to sessions table',
                              user_result VARCHAR(20) COMMENT 'User-provided result: COMPLEX or NON-COMPLEX',
                              user_explanation TEXT COMMENT 'User-provided explanation for their result',
                              correct_result VARCHAR(20) COMMENT 'Correct result: COMPLEX or NON-COMPLEX',
                              feedback TEXT COMMENT 'Expert or AI feedback/explanation',
                              is_correct BOOLEAN DEFAULT FALSE COMMENT 'Whether the user result matches the correct result',
                              question_answers_json TEXT COMMENT 'JSON string storing question-answer pairs',
                              created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                              FOREIGN KEY (session_id) REFERENCES sessions(id) ON DELETE CASCADE,
                              INDEX idx_session_id (session_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ========================================================================
-- STEP 5: CREATE ANALYTICS TABLES
-- ========================================================================

-- Results table
CREATE TABLE results (
                         id BIGINT PRIMARY KEY AUTO_INCREMENT,
                         author_id BIGINT,
                         complexity ENUM('Complex', 'Non-complex'),
                         location_id BIGINT,
                         time TIMESTAMP,
                         FOREIGN KEY (location_id) REFERENCES locations(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Questionnaire sessions table (legacy analytics)
CREATE TABLE questionnaire_sessions (
                                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                        session_id BIGINT,
                                        case_type VARCHAR(50) NOT NULL,
                                        case_id VARCHAR(255),
                                        referral VARCHAR(50),
                                        guidance TEXT,
                                        summary TEXT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ========================================================================
-- STEP 6: INSERT SAMPLE DATA
-- ========================================================================

-- Insert sample hospitals
INSERT INTO hospitals (id, name, location, contact_info, active) VALUES
                                                                     (1, 'Cardiff Royal Infirmary', 'Cardiff, Wales', '029-2074-7747', true),
                                                                     (2, 'Swansea Bay Hospital', 'Swansea, Wales', '01792-123456', true),
                                                                     (3, 'Newtown Medical Centre', 'Newtown, Powys', '01686-123456', true),
                                                                     (4, 'Bangor General Hospital', 'Bangor, Gwynedd', '01248-123456', true);

-- Insert sample users (password is 'password' - you should hash this properly)
INSERT INTO users (id, username, password, role, hospital_id) VALUES
                                                                  (1, 'admin', 'admin123', 'ADMIN', 1),
                                                                  (2, 'staff1', 'staff123', 'STAFF', 1),
                                                                  (3, 'senior1', 'senior123', 'SENIOR_STAFF', 1),
                                                                  (4, 'staff2', 'staff123', 'STAFF', 2);

-- Insert sample locations
INSERT INTO locations (id, latitude, longitude, description) VALUES
                                                                 (1, 51.499407, -3.198634, 'Cardiff'),
                                                                 (2, 51.652701, -3.956335, 'Swansea'),
                                                                 (3, 52.500774, -3.329121, 'Newtown'),
                                                                 (4, 53.215771, -4.132686, 'Bangor');

-- Insert sample results
INSERT INTO results (id, author_id, complexity, location_id, time) VALUES
                                                                       (1, 1, 'Complex', 1, '2025-12-01 09:00:00'),
                                                                       (2, 1, 'Complex', 3, '2025-12-01 09:00:00'),
                                                                       (3, 1, 'Complex', 4, '2025-12-01 09:00:00'),
                                                                       (4, 1, 'Non-complex', 2, '2025-12-01 09:00:00'),
                                                                       (5, 1, 'Complex', 1, '2025-12-01 09:00:00'),
                                                                       (6, 1, 'Non-complex', 4, '2025-12-01 09:00:00'),
                                                                       (7, 1, 'Non-complex', 2, '2025-12-02 14:30:00'),
                                                                       (8, 1, 'Non-complex', 3, '2025-12-02 14:30:00'),
                                                                       (9, 1, 'Non-complex', 4, '2025-12-02 14:30:00'),
                                                                       (10, 1, 'Non-complex', 1, '2025-12-02 14:30:00');

-- Insert sample form questions
INSERT INTO form_questions (id, form_id, text, order_index, required, type, options) VALUES
                                                                                         (1, 1, 'What is your gender?', 1, TRUE, 'RADIO_BUTTON', JSON_ARRAY('Male', 'Female', 'Non-binary', 'Prefer not to say')),
                                                                                         (2, 1, 'What is your blood type?', 2, FALSE, 'MULTIPLE_CHOICE', JSON_ARRAY('A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-', 'Unknown')),
                                                                                         (3, 1, 'Do you have any of the following symptoms? (Select all that apply)', 3, FALSE, 'CHECKBOX', JSON_ARRAY('Fever', 'Cough', 'Headache', 'Fatigue', 'Shortness of breath', 'None')),
                                                                                         (4, 1, 'Do you have any of the following conditions? (Select all that apply)', 4, FALSE, 'CHECKBOX', JSON_ARRAY('Diabetes', 'Hypertension', 'Asthma', 'Heart disease', 'Allergies', 'None')),
                                                                                         (5, 1, 'Are you currently taking any medications?', 5, TRUE, 'RADIO_BUTTON', JSON_ARRAY('Yes', 'No')),
                                                                                         (6, 1, 'Please list any allergies or additional information:', 6, FALSE, 'TEXT', NULL);

-- Insert form answer option weights
INSERT INTO form_answer_options (question_id, option_text, weight) VALUES
                                                                       (2, 'A+', 2), (2, 'A-', 5), (2, 'B+', 2), (2, 'B-', 5),
                                                                       (2, 'AB+', 3), (2, 'AB-', 8), (2, 'O+', 1), (2, 'O-', 6), (2, 'Unknown', 0),
                                                                       (3, 'Fever', 5), (3, 'Cough', 3), (3, 'Headache', 2),
                                                                       (3, 'Fatigue', 2), (3, 'Shortness of breath', 10), (3, 'None', 0),
                                                                       (4, 'Diabetes', 8), (4, 'Hypertension', 7), (4, 'Asthma', 6),
                                                                       (4, 'Heart disease', 12), (4, 'Allergies', 3), (4, 'None', 0),
                                                                       (5, 'Yes', 5), (5, 'No', 0);

-- ========================================================================
-- END OF SCHEMA
-- ========================================================================