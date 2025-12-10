package org.example.team6wbs.questionnaire.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class QuestionnaireSessionRepository {
    private final JdbcTemplate jdbc;
    private static final Logger log = LoggerFactory.getLogger(QuestionnaireSessionRepository.class);

    public QuestionnaireSessionRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // saving session results to db (insert)
    public void saveResults(Long sessionId, String caseType, String caseId,
                            String referral, String guidance, String summary){
        String sql = "INSERT INTO questionnaire_sessions (session_id, case_type, case_id, referral, guidance, summary) VALUES (?, ?, ?, ?, ?, ?)";
        try {
            jdbc.update(sql, sessionId, caseType, caseId, referral, guidance, summary);
        } catch (Exception e) {
            log.error("Error inserting questionnaire_sessions for sessionId={}: {}", sessionId, e.getMessage(), e);
            throw e;
        }
    }

    // upsert: insert or update existing row (uses MySQL ON DUPLICATE KEY)
    public void saveOrUpdateResults(Long sessionId, String caseType, String caseId,
                                    String referral, String guidance, String summary) {
        String sql = "INSERT INTO questionnaire_sessions (session_id, case_type, case_id, referral, guidance, summary) VALUES (?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE case_type = VALUES(case_type), case_id = VALUES(case_id), referral = VALUES(referral), guidance = VALUES(guidance), summary = VALUES(summary)";
        try {
            jdbc.update(sql, sessionId, caseType, caseId, referral, guidance, summary);
        } catch (Exception e) {
            log.error("Error upserting questionnaire_sessions for sessionId={}: {}", sessionId, e.getMessage(), e);
            throw e;
        }
    }

    // finding patient case details
    public List<Map<String, Object>> findPatientCase(){
        String sql = "SELECT session_id, case_id, referral FROM questionnaire_sessions " +
                "WHERE case_type = 'PATIENT_CASE' " +
                "ORDER BY case_id DESC";

        return jdbc.queryForList(sql);
    }

    public List<Map<String, Object>> findEducationalCase(){
        String sql = "SELECT session_id, case_id, referral FROM questionnaire_sessions " +
                "WHERE case_type = 'EDUCATIONAL' " +
                "ORDER BY case_id DESC";

        return jdbc.queryForList(sql);
    }

    // finding completed questionnaire by session
    public Map<String, Object> findSession(Long sessionId){
        String sql = "SELECT * FROM questionnaire_sessions WHERE session_id = ?";
        return jdbc.queryForMap(sql, sessionId);
    }

    // returns Optional containing the stored case_type for given sessionId, or empty if not found
    public Optional<String> getSessionType(Long sessionId) {
        String sql = "SELECT case_type FROM questionnaire_sessions WHERE session_id = ?";
        try {
            String type = jdbc.queryForObject(sql, String.class, sessionId);
            return Optional.ofNullable(type);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    // checks whether a results row exists for given sessionId
    public boolean existsById(Long sessionId) {
        String sql = "SELECT COUNT(1) FROM questionnaire_sessions WHERE session_id = ?";
        Integer count = jdbc.queryForObject(sql, Integer.class, sessionId);
        return count != null && count > 0;
    }
}
