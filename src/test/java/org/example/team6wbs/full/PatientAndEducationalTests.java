package org.example.team6wbs.full;

import org.example.team6wbs.questionnaire.repository.QuestionnaireSessionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "testuser", roles = {"STAFF"})
@Transactional
public class PatientAndEducationalTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private QuestionnaireSessionRepository sessionRepo;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    public void educationalCasesIsDisplayed() throws Exception {
        mvc.perform(get("/educationalCases"))
                .andDo(print())
                .andExpect(status().isOk());
    }

    @Test
    public void patientCasesIsDisplayed() throws Exception {
        mvc.perform(get("/patientCases"))
                .andDo(print())
                .andExpect(status().isOk());
    }


    @Test
    public void casesIsDisplayed() throws Exception {
        jdbc.execute("DELETE FROM questionnaire_sessions");
        jdbc.update("INSERT INTO questionnaire_sessions (session_id, case_type, case_id, referral, guidance, summary) " +
                "VALUES (999, 'PATIENT_CASE', 'TEST_999', 'TEST', 'TEST', 'TEST' )");
        jdbc.update("INSERT INTO questionnaire_sessions (session_id, case_type, case_id, referral, guidance, summary) " +
                "VALUES (666, 'EDUCATIONAL', 'TEST_666', 'TEST', 'TEST', 'TEST' )");

        // Verify patientCases endpoint returns OK and has patientCases model attribute
        mvc.perform(get("/patientCases"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("patientCases"));

        // Verify educationalCases endpoint returns OK and has educationalSessions model attribute
        mvc.perform(get("/educationalCases"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("educationalSessions"));

    }


    public QuestionnaireSessionRepository getSessionRepo() {
        return sessionRepo;
    }

    public void setSessionRepo(QuestionnaireSessionRepository sessionRepo) {
        this.sessionRepo = sessionRepo;
    }
}
