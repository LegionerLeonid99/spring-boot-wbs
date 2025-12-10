-- Form schema cleanup
DROP TABLE IF EXISTS form_answer_options;
DROP TABLE IF EXISTS form_answer;
DROP TABLE IF EXISTS form_response;
DROP TABLE IF EXISTS form_questions;

-- Table for form questions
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

-- Table for form responses (aggregate root)
-- This table stores both DRAFT and SUBMITTED form responses
-- To view drafts: SELECT * FROM form_response WHERE status = 'DRAFT';
-- To view submitted: SELECT * FROM form_response WHERE status = 'SUBMITTED';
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

-- Table for form answers (child of form_response)
-- Answers are linked to form_response via form_response_id
-- To view answers for a specific response: SELECT * FROM form_answer WHERE form_response_id = ?;
-- To view all draft answers:
--   SELECT fa.* FROM form_answer fa
--   JOIN form_response fr ON fa.form_response_id = fr.id
--   WHERE fr.status = 'DRAFT';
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

-- Table for form answer options with weights
-- This table stores predefined answer options and their complexity weights
-- Used to calculate initial weight before questionnaire
CREATE TABLE form_answer_options (
                                     id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                     question_id BIGINT NOT NULL,
                                     option_text VARCHAR(500) NOT NULL,
                                     weight BIGINT DEFAULT 0 COMMENT 'Weight to add to initial complexity score',
                                     INDEX idx_question_id (question_id),
                                     FOREIGN KEY (question_id) REFERENCES form_questions(id) ON DELETE CASCADE,
                                     UNIQUE KEY unique_question_option (question_id, option_text)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- Insert diverse sample questions for Patient Intake Form
INSERT INTO form_questions (form_id, text, order_index, required, type, options) VALUES
                                                                                     -- Radio button question (single selection)
                                                                                     (1, 'What is your gender?', 1, TRUE, 'RADIO_BUTTON', JSON_ARRAY('Male', 'Female', 'Non-binary', 'Prefer not to say')),

                                                                                     -- Multiple choice question (single selection)
                                                                                     (1, 'What is your blood type?', 2, FALSE, 'MULTIPLE_CHOICE', JSON_ARRAY('A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-', 'Unknown')),

                                                                                     -- Checkbox question (multiple selections)
                                                                                     (1, 'Do you have any of the following symptoms? (Select all that apply)', 3, FALSE, 'CHECKBOX', JSON_ARRAY('Fever', 'Cough', 'Headache', 'Fatigue', 'Shortness of breath', 'None')),

                                                                                     -- Another checkbox for medical history
                                                                                     (1, 'Do you have any of the following conditions? (Select all that apply)', 4, FALSE, 'CHECKBOX', JSON_ARRAY('Diabetes', 'Hypertension', 'Asthma', 'Heart disease', 'Allergies', 'None')),

                                                                                     -- Radio button for Yes/No question
                                                                                     (1, 'Are you currently taking any medications?', 5, TRUE, 'RADIO_BUTTON', JSON_ARRAY('Yes', 'No')),

                                                                                     -- Text area for additional information
                                                                                     (1, 'Please list any allergies or additional information:', 6, FALSE, 'TEXT', NULL);

-- Note: The form now showcases:
-- - TEXT fields for open-ended responses
-- - RADIO_BUTTON for single selection with visual radio buttons
-- - MULTIPLE_CHOICE for single selection from a list
-- - CHECKBOX for multiple selection options

-- Insert weights for form answer options
-- Blood type weights (question_id = 2, order_index = 2)
INSERT INTO form_answer_options (question_id, option_text, weight) VALUES
                                                                       (2, 'A+', 2),
                                                                       (2, 'A-', 5),
                                                                       (2, 'B+', 2),
                                                                       (2, 'B-', 5),
                                                                       (2, 'AB+', 3),
                                                                       (2, 'AB-', 8),
                                                                       (2, 'O+', 1),
                                                                       (2, 'O-', 6),
                                                                       (2, 'Unknown', 0);

-- Symptom weights (question_id = 3, order_index = 3)
INSERT INTO form_answer_options (question_id, option_text, weight) VALUES
                                                                       (3, 'Fever', 5),
                                                                       (3, 'Cough', 3),
                                                                       (3, 'Headache', 2),
                                                                       (3, 'Fatigue', 2),
                                                                       (3, 'Shortness of breath', 10),
                                                                       (3, 'None', 0);

-- Medical condition weights (question_id = 4, order_index = 4)
INSERT INTO form_answer_options (question_id, option_text, weight) VALUES
                                                                       (4, 'Diabetes', 8),
                                                                       (4, 'Hypertension', 7),
                                                                       (4, 'Asthma', 6),
                                                                       (4, 'Heart disease', 12),
                                                                       (4, 'Allergies', 3),
                                                                       (4, 'None', 0);

-- Medication weights (question_id = 5, order_index = 5)
INSERT INTO form_answer_options (question_id, option_text, weight) VALUES
                                                                       (5, 'Yes', 5),
                                                                       (5, 'No', 0);


CREATE TABLE IF NOT EXISTS locations (
                                         id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                         latitude DOUBLE,
                                         longitude DOUBLE,
                                         description TEXT
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS results (
                                       id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                       author_id BIGINT,
                                       complexity ENUM('Complex', 'Non-complex'),
                                       location_id BIGINT,
                                       time TIMESTAMP,
                                       FOREIGN KEY (location_id) REFERENCES locations(id)
) ENGINE = InnoDB;


# CREATE TABLE IF NOT EXISTS patientCases (
#
# )

CREATE TABLE IF NOT EXISTS questionnaire_sessions(
                                                     session_id BIGINT PRIMARY KEY,
                                                     case_type VARCHAR(50) NOT NULL,
                                                     case_id VARCHAR(255),
    #complexity??
                                                     referral VARCHAR(50),
                                                     guidance TEXT,
                                                     summary TEXT
)