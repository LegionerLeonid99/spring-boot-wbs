package org.example.team6wbs.questionnaire.repository;

import org.example.team6wbs.questionnaire.entity.ScenarioFeedback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class ScenarioFeedbackRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<ScenarioFeedback> rowMapper = (rs, rowNum) -> {
        ScenarioFeedback sf = new ScenarioFeedback();
        sf.setId(rs.getLong("id"));
        sf.setScenarioId(rs.getLong("scenario_id"));
        sf.setQuestionId(rs.getLong("question_id"));
        sf.setAnswerId(rs.getLong("answer_id"));
        sf.setFeedbackText(rs.getString("feedback_text"));
        return sf;
    };

    public ScenarioFeedbackRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public ScenarioFeedback save(ScenarioFeedback scenarioFeedback) {
        if (scenarioFeedback.getId() == null) {
            return insert(scenarioFeedback);
        } else {
            return update(scenarioFeedback);
        }
    }

    private ScenarioFeedback insert(ScenarioFeedback scenarioFeedback) {
        String sql = "INSERT INTO scenario_feedback (scenario_id, question_id, answer_id, feedback_text) VALUES (?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, scenarioFeedback.getScenarioId());
            ps.setLong(2, scenarioFeedback.getQuestionId());
            ps.setLong(3, scenarioFeedback.getAnswerId());
            ps.setString(4, scenarioFeedback.getFeedbackText());
            return ps;
        }, keyHolder);

        scenarioFeedback.setId(keyHolder.getKey().longValue());
        return scenarioFeedback;
    }

    private ScenarioFeedback update(ScenarioFeedback scenarioFeedback) {
        String sql = "UPDATE scenario_feedback SET scenario_id = ?, question_id = ?, answer_id = ?, feedback_text = ? WHERE id = ?";
        jdbcTemplate.update(sql,
                scenarioFeedback.getScenarioId(),
                scenarioFeedback.getQuestionId(),
                scenarioFeedback.getAnswerId(),
                scenarioFeedback.getFeedbackText(),
                scenarioFeedback.getId());
        return scenarioFeedback;
    }

    public List<ScenarioFeedback> findByScenarioId(long scenarioId) {
        String sql = "SELECT id, scenario_id, question_id, answer_id, feedback_text FROM scenario_feedback WHERE scenario_id = ?";
        return jdbcTemplate.query(sql, rowMapper, scenarioId);
    }

    public Optional<ScenarioFeedback> findByScenarioQuestionAndAnswer(long scenarioId, long questionId, long answerId) {
        String sql = "SELECT id, scenario_id, question_id, answer_id, feedback_text FROM scenario_feedback WHERE scenario_id = ? AND question_id = ? AND answer_id = ?";
        List<ScenarioFeedback> results = jdbcTemplate.query(sql, rowMapper, scenarioId, questionId, answerId);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public List<ScenarioFeedback> findByScenarioAndQuestion(long scenarioId, long questionId) {
        String sql = "SELECT id, scenario_id, question_id, answer_id, feedback_text FROM scenario_feedback WHERE scenario_id = ? AND question_id = ?";
        return jdbcTemplate.query(sql, rowMapper, scenarioId, questionId);
    }

    public void deleteByScenarioId(long scenarioId) {
        String sql = "DELETE FROM scenario_feedback WHERE scenario_id = ?";
        jdbcTemplate.update(sql, scenarioId);
    }

    public void deleteById(long id) {
        String sql = "DELETE FROM scenario_feedback WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }
}

