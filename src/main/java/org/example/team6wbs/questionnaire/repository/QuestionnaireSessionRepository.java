
package org.example.team6wbs.questionnaire.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class QuestionnaireSessionRepository {
    private final JdbcTemplate jdbc;

    public QuestionnaireSessionRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    //saving session results to db
    public void saveResults(Long sessionId, String caseType, String caseId,
                            String referral, String guidance, String summary){
        System.out.println("save results is called");
        String sql = "INSERT INTO questionnaire_sessions (" +
                "session_id, case_type, case_id, referral, guidance, summary) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        jdbc.update(sql, sessionId, caseType, caseId,
                referral, guidance, summary);
    }

    //finding patient case details
    public List<Map<String, Object>> findPatientCase(){
        System.out.println("findPatientCase is called");
        String sql = "SELECT session_id, case_id, referral FROM questionnaire_sessions " +
                "WHERE case_type = 'PATIENT_CASE'" +
                "ORDER BY case_id DESC";

        return jdbc.queryForList(sql);
    }

    public List<Map<String, Object>> findEducationalCase(){
        System.out.println("findEducationalCase is called");
        String sql = "SELECT session_id, case_id, referral FROM questionnaire_sessions " +
                "WHERE case_type = 'EDUCATIONAL'" +
                "ORDER BY case_id DESC";

        return jdbc.queryForList(sql);
    }

    //finding comoleted qyestionnaire by session
    public Map<String, Object> findSession(Long sessionId){
        System.out.println("findSession is called");
        String sql = "SELECT * FROM questionnaire_sessions WHERE session_id = ?";
        return jdbc.queryForMap(sql, sessionId);
    }

}
