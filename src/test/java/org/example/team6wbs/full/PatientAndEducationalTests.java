package org.example.team6wbs.full;

import org.example.team6wbs.questionnaire.repository.QuestionnaireSessionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.sql.init.mode=always",
        "spring.jpa.hibernate.ddl-auto=create-drop"  // This drops and recreates tables
})
@AutoConfigureMockMvc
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
                "VALUES (999, 'PATIENT_TEST', 'TEST_999', 'TEST', 'TEST', 'TEST' )");
        jdbc.update("INSERT INTO questionnaire_sessions (session_id, case_type, case_id, referral, guidance, summary) " +
                "VALUES (666, 'EDUCATIONAL_TEST', 'TEST_666', 'TEST', 'TEST', 'TEST' )");

        MvcResult patResult = mvc
                .perform(get("/patientCases"))
                .andDo(print())
                .andExpect(status().isOk())
                .andReturn();

        String patContent = patResult.getResponse().getContentAsString();
        assertTrue(patContent.contains("PATIENT_TEST"));

        MvcResult eduResult = mvc
                .perform(get("/educationalCases"))
                .andDo(print())
                .andExpect(status().isOk())
                .andReturn();

        String eduContent = eduResult.getResponse().getContentAsString();
        assertTrue(eduContent.contains("EDUCATIONAL_TEST"));




    }


    public QuestionnaireSessionRepository getSessionRepo() {
        return sessionRepo;
    }

    public void setSessionRepo(QuestionnaireSessionRepository sessionRepo) {
        this.sessionRepo = sessionRepo;
    }
}
