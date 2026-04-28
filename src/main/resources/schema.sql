-- ========================================================================
-- Complete Database Schema for WBS Application (H2 Compatible)
-- ========================================================================

-- STEP 1: DROP ALL EXISTING TABLES
-- ========================================================================

-- Form related tables
DROP TABLE IF EXISTS form_answer_options;
DROP TABLE IF EXISTS form_answer;
DROP TABLE IF EXISTS form_response;
DROP TABLE IF EXISTS form_questions;

-- Questionnaire related tables
DROP TABLE IF EXISTS quiz_results;
DROP TABLE IF EXISTS scenario_feedback;
DROP TABLE IF EXISTS scenario_answers;
DROP TABLE IF EXISTS scenario_questions;
DROP TABLE IF EXISTS session_answers;
DROP TABLE IF EXISTS scenarios;
DROP TABLE IF EXISTS answers;
DROP TABLE IF EXISTS questions;
DROP TABLE IF EXISTS sessions;

-- Analytics tables
DROP TABLE IF EXISTS results;
DROP TABLE IF EXISTS locations;
DROP TABLE IF EXISTS questionnaire_sessions;
DROP TABLE IF EXISTS question_categories;

-- User management
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS hospitals;

-- ========================================================================
-- STEP 2: CREATE BASE TABLES
-- ========================================================================

CREATE TABLE hospitals (
                           id BIGINT PRIMARY KEY AUTO_INCREMENT,
                           name VARCHAR(255) NOT NULL,
                           location VARCHAR(255) NOT NULL,
                           contact_info VARCHAR(255) NOT NULL,
                           active BOOLEAN NOT NULL DEFAULT TRUE,
                           created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                           updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE users (
                       id BIGINT PRIMARY KEY AUTO_INCREMENT,
                       username VARCHAR(255) NOT NULL UNIQUE,
                       password VARCHAR(255) NOT NULL,
                       role VARCHAR(50) NOT NULL COMMENT 'SENIOR_STAFF, ADMIN, or STAFF',
                       hospital_id BIGINT,
                       FOREIGN KEY (hospital_id) REFERENCES hospitals(id) ON DELETE SET NULL
);

CREATE INDEX idx_username ON users(username);
CREATE INDEX idx_role ON users(role);

CREATE TABLE locations (
                           id BIGINT PRIMARY KEY AUTO_INCREMENT,
                           latitude DOUBLE,
                           longitude DOUBLE,
                           description TEXT
);

-- ========================================================================
-- STEP 3: CREATE FORM TABLES (Fixed Keywords)
-- ========================================================================

CREATE TABLE form_questions (
                                id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                form_id BIGINT NOT NULL,
                                text VARCHAR(1024) NOT NULL,
                                order_index INT NOT NULL,
                                required BOOLEAN NOT NULL DEFAULT FALSE,
                                `type` VARCHAR(50) NOT NULL, -- Escaped keyword
                                options JSON NULL COMMENT 'JSON array of options'
);

CREATE INDEX idx_form_id ON form_questions(form_id);

CREATE TABLE form_response (
                               id BIGINT PRIMARY KEY AUTO_INCREMENT,
                               version INT DEFAULT 0 NOT NULL COMMENT 'Optimistic locking version for concurrent form updates',
                               form_id BIGINT NOT NULL,
                               patient_id BIGINT NOT NULL,
                               status VARCHAR(20) NOT NULL COMMENT 'DRAFT or SUBMITTED',
                               created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
                               updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP NOT NULL
);

CREATE INDEX idx_form_response_form_id ON form_response(form_id);
CREATE INDEX idx_patient_id ON form_response(patient_id);
CREATE INDEX idx_status ON form_response(status);

-- ========================================================================
-- STEP 4: CONCURRENT FORM OPERATIONS INDEXES
-- ========================================================================

-- Composite index for patient-based draft loading with timestamp ordering
-- Supports query: SELECT * FROM form_response WHERE patient_id = ? ORDER BY updated_at DESC LIMIT 1
CREATE INDEX idx_form_response_patient_updated ON form_response(patient_id, updated_at);

-- Index covering common filter patterns in form operations
-- Optimizes queries filtering by status and form_id combinations
CREATE INDEX idx_form_response_status_formid ON form_response(status, form_id);

CREATE TABLE form_answer (
                             id BIGINT PRIMARY KEY AUTO_INCREMENT,
                             form_response_id BIGINT NOT NULL,
                             question_id BIGINT NOT NULL,
                             `value` VARCHAR(2048) COMMENT 'The answer text or selected option', -- Escaped keyword
                             created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
                             FOREIGN KEY (form_response_id) REFERENCES form_response(id) ON DELETE CASCADE,
                             FOREIGN KEY (question_id) REFERENCES form_questions(id)
);

CREATE INDEX idx_form_response_id ON form_answer(form_response_id);
CREATE INDEX idx_form_answer_question_id ON form_answer(question_id);

CREATE TABLE form_answer_options (
                                     id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                     question_id BIGINT NOT NULL,
                                     option_text VARCHAR(500) NOT NULL,
                                     weight BIGINT DEFAULT 0,
                                     FOREIGN KEY (question_id) REFERENCES form_questions(id) ON DELETE CASCADE,
                                     UNIQUE KEY unique_question_option (question_id, option_text)
);

CREATE INDEX idx_form_answer_options_question_id ON form_answer_options(question_id);

-- ========================================================================
-- STEP 4: CREATE QUESTIONNAIRE MODULE TABLES
-- ========================================================================

CREATE TABLE sessions (
                          id BIGINT PRIMARY KEY AUTO_INCREMENT,
                          session_type VARCHAR(50) NOT NULL,
                          user_id BIGINT NOT NULL,
                          created_at DATETIME NOT NULL,
                          updated_at DATETIME,
                          is_completed BOOLEAN DEFAULT FALSE,
                          initial_weight BIGINT,
                          education_mode VARCHAR(20),
                          education_category VARCHAR(50),
                          education_scenario_id BIGINT,
                          current_progress_url VARCHAR(500),
                          FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX idx_session_type ON sessions(session_type);
CREATE INDEX idx_user_id ON sessions(user_id);

CREATE TABLE questions (
                           id BIGINT PRIMARY KEY AUTO_INCREMENT,
                           text VARCHAR(1000) NOT NULL,
                           is_first_question BOOLEAN NOT NULL DEFAULT FALSE,
                           suggestion VARCHAR(2000),
                           category VARCHAR(50),
                           information_point VARCHAR(2000),
                           image_path VARCHAR(500)
);

CREATE INDEX idx_category ON questions(category);
CREATE INDEX idx_is_first_question ON questions(is_first_question);

CREATE TABLE answers (
                         id BIGINT PRIMARY KEY AUTO_INCREMENT,
                         question_id BIGINT NOT NULL,
                         next_question_id BIGINT,
                         text VARCHAR(500) NOT NULL,
                         weight BIGINT,
                         end_message VARCHAR(500),
                         FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE,
                         FOREIGN KEY (next_question_id) REFERENCES questions(id) ON DELETE SET NULL
);

CREATE INDEX idx_question_id ON answers(question_id);
CREATE INDEX idx_next_question_id ON answers(next_question_id);

CREATE TABLE session_answers (
                                 id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                 session_id BIGINT NOT NULL,
                                 question_id BIGINT NOT NULL,
                                 answer_id BIGINT NOT NULL,
                                 answered_at DATETIME NOT NULL,
                                 FOREIGN KEY (session_id) REFERENCES sessions(id) ON DELETE CASCADE,
                                 FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE,
                                 FOREIGN KEY (answer_id) REFERENCES answers(id) ON DELETE CASCADE,
                                 UNIQUE KEY unique_session_question (session_id, question_id)
);

CREATE TABLE scenarios (
                           id BIGINT PRIMARY KEY AUTO_INCREMENT,
                           title VARCHAR(500) NOT NULL,
                           category VARCHAR(50) NOT NULL,
                           scenario_text TEXT NOT NULL,
                           is_published BOOLEAN DEFAULT FALSE,
                           complexity_result VARCHAR(20),
                           overall_feedback TEXT,
                           created_at DATETIME NOT NULL,
                           updated_at DATETIME
);

CREATE TABLE scenario_questions (
                                    id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                    scenario_id BIGINT NOT NULL,
                                    question_id BIGINT NOT NULL,
                                    order_index INT NOT NULL,
                                    FOREIGN KEY (scenario_id) REFERENCES scenarios(id) ON DELETE CASCADE,
                                    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE,
                                    UNIQUE KEY unique_scenario_question (scenario_id, question_id)
);

CREATE TABLE scenario_answers (
                                  id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                  scenario_id BIGINT NOT NULL,
                                  question_id BIGINT NOT NULL,
                                  answer_id BIGINT NOT NULL,
                                  FOREIGN KEY (scenario_id) REFERENCES scenarios(id) ON DELETE CASCADE,
                                  FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE,
                                  FOREIGN KEY (answer_id) REFERENCES answers(id) ON DELETE CASCADE,
                                  UNIQUE KEY unique_scenario_question_answer (scenario_id, question_id)
);

CREATE TABLE scenario_feedback (
                                   id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                   scenario_id BIGINT NOT NULL,
                                   question_id BIGINT NOT NULL,
                                   answer_id BIGINT NOT NULL,
                                   feedback_text TEXT NOT NULL,
                                   FOREIGN KEY (scenario_id) REFERENCES scenarios(id) ON DELETE CASCADE,
                                   FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE,
                                   FOREIGN KEY (answer_id) REFERENCES answers(id) ON DELETE CASCADE,
                                   UNIQUE KEY unique_scenario_question_answer_feedback (scenario_id, question_id, answer_id)
);

CREATE TABLE quiz_results (
                              id BIGINT PRIMARY KEY AUTO_INCREMENT,
                              session_id BIGINT NOT NULL,
                              user_result VARCHAR(20),
                              user_explanation TEXT,
                              correct_result VARCHAR(20),
                              feedback TEXT,
                              is_correct BOOLEAN DEFAULT FALSE,
                              question_answers_json TEXT,
                              created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                              FOREIGN KEY (session_id) REFERENCES sessions(id) ON DELETE CASCADE
);

-- ========================================================================
-- STEP 5: CREATE ANALYTICS TABLES
-- ========================================================================

CREATE TABLE results (
                         id BIGINT PRIMARY KEY AUTO_INCREMENT,
                         author_id BIGINT,
                         complexity ENUM('Complex', 'Non-complex'),
                         location_id BIGINT,
                         time TIMESTAMP,
                         FOREIGN KEY (location_id) REFERENCES locations(id)
);

-- ========================================================================
-- STEP 6: OPTIMISATION INDEXES FOR ANALYTICS ENDPOINT
-- ========================================================================
-- These indexes are critical for the /api/analytics/location endpoint performance
-- under concurrent load. They optimize the author_id-based result retrieval query.

-- Composite index for filtering by author_id and ordering by time (descending)
-- This supports the main analytics query pattern:
--   SELECT * FROM results WHERE author_id = ? ORDER BY time DESC LIMIT 100
-- Using this composite index, MySQL can avoid filesort and use index scan directly
CREATE INDEX idx_results_author_id_time ON results(author_id, time DESC);

-- Covering index that includes all columns needed by analytics queries
-- This allows MySQL to serve the entire query from the index without table lookup
-- Pattern: SELECT id, complexity FROM results WHERE author_id = ? ORDER BY time LIMIT 100
CREATE INDEX idx_results_author_covering ON results(author_id, time, complexity, id);

CREATE TABLE questionnaire_sessions (
                                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                        session_id BIGINT,
                                        case_type VARCHAR(50) NOT NULL,
                                        case_id VARCHAR(255),
                                        referral VARCHAR(50),
                                        guidance TEXT,
                                        summary TEXT
);

-- ========================================================================
-- STEP 7: INSERT SAMPLE DATA
-- ========================================================================

INSERT INTO hospitals (id, name, location, contact_info, active) VALUES
                                                                     (1, 'Cardiff Royal Infirmary', 'Cardiff, Wales', '029-2074-7747', true),
                                                                     (2, 'Swansea Bay Hospital', 'Swansea, Wales', '01792-123456', true),
                                                                     (3, 'Newtown Medical Centre', 'Newtown, Powys', '01686-123456', true),
                                                                     (4, 'Bangor General Hospital', 'Bangor, Gwynedd', '01248-123456', true);

INSERT INTO users (id, username, password, role, hospital_id) VALUES
                                                                  (1, 'senior_staff', '$2a$10$7QJH8jFh8JH8jFh8JH8jeOa8jFh8JH8jFh8JH8jFh8JH8jFh8JH8jFh', 'SENIOR_STAFF', 1),
                                                                  (2, 'staff_member', '$2a$10$LJH8jFh8JH8jFh8JH8jeOa8jFh8JH8jFh8JH8jFh8JH8jFh8JH8jFh8', 'STAFF', 3);

INSERT INTO locations (id, latitude, longitude, description) VALUES
                                                                 (1, 51.499407, -3.198634, 'Cardiff'),
                                                                 (2, 51.652701, -3.956335, 'Swansea'),
                                                                 (3, 52.500774, -3.329121, 'Newtown'),
                                                                 (4, 53.215771, -4.132686, 'Bangor');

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

INSERT INTO form_questions (id, form_id, text, order_index, required, `type`, options) VALUES
                                                                                           (1, 1, 'What is your gender?', 1, TRUE, 'RADIO_BUTTON', '["Male", "Female", "Non-binary", "Prefer not to say"]'),
                                                                                           (2, 1, 'What is your blood type?', 2, FALSE, 'MULTIPLE_CHOICE', '["A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-", "Unknown"]'),
                                                                                           (3, 1, 'Do you have any of the following symptoms? (Select all that apply)', 3, FALSE, 'CHECKBOX', '["Fever", "Cough", "Headache", "Fatigue", "Shortness of breath", "None"]'),
                                                                                           (4, 1, 'Do you have any of the following conditions? (Select all that apply)', 4, FALSE, 'CHECKBOX', '["Diabetes", "Hypertension", "Asthma", "Heart disease", "Allergies", "None"]'),
                                                                                           (5, 1, 'Are you currently taking any medications?', 5, TRUE, 'RADIO_BUTTON', '["Yes", "No"]'),
                                                                                           (6, 1, 'Please list any allergies or additional information:', 6, FALSE, 'TEXT', NULL);

INSERT INTO form_answer_options (question_id, option_text, weight) VALUES
                                                                       (2, 'A+', 2), (2, 'A-', 5), (2, 'B+', 2), (2, 'B-', 5),
                                                                       (2, 'AB+', 3), (2, 'AB-', 8), (2, 'O+', 1), (2, 'O-', 6), (2, 'Unknown', 0),
                                                                       (3, 'Fever', 5), (3, 'Cough', 3), (3, 'Headache', 2),
                                                                       (3, 'Fatigue', 2), (3, 'Shortness of breath', 10), (3, 'None', 0),
                                                                       (4, 'Diabetes', 8), (4, 'Hypertension', 7), (4, 'Asthma', 6),
                                                                       (4, 'Heart disease', 12), (4, 'Allergies', 3), (4, 'None', 0),
                                                                       (5, 'Yes', 5), (5, 'No', 0);

-- ========================================================================