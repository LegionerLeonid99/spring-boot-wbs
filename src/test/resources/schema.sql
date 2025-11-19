-- H2 Test Schema (simplified for H2 compatibility)

-- Table for form questions
CREATE TABLE IF NOT EXISTS questions (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                           form_id BIGINT NOT NULL,
                           text VARCHAR(1024) NOT NULL,
                           order_index INT NOT NULL,
                           required BOOLEAN NOT NULL DEFAULT FALSE,
                           type VARCHAR(50) NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_form_id ON questions(form_id);

-- Table for form responses (aggregate root)
CREATE TABLE IF NOT EXISTS form_response (
                               id BIGINT AUTO_INCREMENT PRIMARY KEY,
                               form_id BIGINT NOT NULL,
                               patient_id BIGINT NOT NULL,
                               status VARCHAR(20) NOT NULL,
                               created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
                               updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_form_response_form_id ON form_response(form_id);
CREATE INDEX IF NOT EXISTS idx_form_response_patient_id ON form_response(patient_id);

-- Table for form answers (child of form_response)
CREATE TABLE IF NOT EXISTS form_answer (
                             id BIGINT AUTO_INCREMENT PRIMARY KEY,
                             form_response_id BIGINT NOT NULL,
                             question_id BIGINT NOT NULL,
                             "VALUE" VARCHAR(2048),
                             created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
                             FOREIGN KEY (form_response_id) REFERENCES form_response(id) ON DELETE CASCADE,
                             FOREIGN KEY (question_id) REFERENCES questions(id)
);

CREATE INDEX IF NOT EXISTS idx_form_answer_response_id ON form_answer(form_response_id);
CREATE INDEX IF NOT EXISTS idx_form_answer_question_id ON form_answer(question_id);


