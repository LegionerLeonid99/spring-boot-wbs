package org.example.team6wbs.questionnaire.repository;

import org.example.team6wbs.questionnaire.entity.ScenarioAnswer;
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
public class ScenarioAnswerRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<ScenarioAnswer> rowMapper = (rs, rowNum) -> {
        ScenarioAnswer sa = new ScenarioAnswer();
        sa.setId(rs.getLong("id"));
        sa.setScenarioId(rs.getLong("scenario_id"));
        sa.setQuestionId(rs.getLong("question_id"));
        sa.setAnswerId(rs.getLong("answer_id"));
        return sa;
    };

    public ScenarioAnswerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public ScenarioAnswer save(ScenarioAnswer scenarioAnswer) {
        if (scenarioAnswer.getId() == null) {
            return insert(scenarioAnswer);
        } else {
            return update(scenarioAnswer);
        }
    }

    private ScenarioAnswer insert(ScenarioAnswer scenarioAnswer) {
        String sql = "INSERT INTO scenario_answers (scenario_id, question_id, answer_id) VALUES (?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, scenarioAnswer.getScenarioId());
            ps.setLong(2, scenarioAnswer.getQuestionId());
            ps.setLong(3, scenarioAnswer.getAnswerId());
            return ps;
        }, keyHolder);

        scenarioAnswer.setId(keyHolder.getKey().longValue());
        return scenarioAnswer;
    }

    private ScenarioAnswer update(ScenarioAnswer scenarioAnswer) {
        String sql = "UPDATE scenario_answers SET scenario_id = ?, question_id = ?, answer_id = ? WHERE id = ?";
        jdbcTemplate.update(sql,
                scenarioAnswer.getScenarioId(),
                scenarioAnswer.getQuestionId(),
                scenarioAnswer.getAnswerId(),
                scenarioAnswer.getId());
        return scenarioAnswer;
    }

    public List<ScenarioAnswer> findByScenarioId(long scenarioId) {
        String sql = "SELECT id, scenario_id, question_id, answer_id FROM scenario_answers WHERE scenario_id = ?";
        return jdbcTemplate.query(sql, rowMapper, scenarioId);
    }

    public Optional<ScenarioAnswer> findByScenarioAndQuestion(long scenarioId, long questionId) {
        String sql = "SELECT id, scenario_id, question_id, answer_id FROM scenario_answers WHERE scenario_id = ? AND question_id = ?";
        List<ScenarioAnswer> results = jdbcTemplate.query(sql, rowMapper, scenarioId, questionId);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public void deleteByScenarioId(long scenarioId) {
        String sql = "DELETE FROM scenario_answers WHERE scenario_id = ?";
        jdbcTemplate.update(sql, scenarioId);
    }

    public void deleteById(long id) {
        String sql = "DELETE FROM scenario_answers WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }
}

