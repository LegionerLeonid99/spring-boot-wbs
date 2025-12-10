package org.example.team6wbs.questionnaire.repository;

import org.example.team6wbs.questionnaire.entity.ScenarioQuestion;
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
public class ScenarioQuestionRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<ScenarioQuestion> rowMapper = (rs, rowNum) -> {
        ScenarioQuestion sq = new ScenarioQuestion();
        sq.setId(rs.getLong("id"));
        sq.setScenarioId(rs.getLong("scenario_id"));
        sq.setQuestionId(rs.getLong("question_id"));
        sq.setOrderIndex(rs.getInt("order_index"));
        return sq;
    };

    public ScenarioQuestionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public ScenarioQuestion save(ScenarioQuestion scenarioQuestion) {
        if (scenarioQuestion.getId() == null) {
            return insert(scenarioQuestion);
        } else {
            return update(scenarioQuestion);
        }
    }

    private ScenarioQuestion insert(ScenarioQuestion scenarioQuestion) {
        String sql = "INSERT INTO scenario_questions (scenario_id, question_id, order_index) VALUES (?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, scenarioQuestion.getScenarioId());
            ps.setLong(2, scenarioQuestion.getQuestionId());
            ps.setInt(3, scenarioQuestion.getOrderIndex());
            return ps;
        }, keyHolder);

        scenarioQuestion.setId(keyHolder.getKey().longValue());
        return scenarioQuestion;
    }

    private ScenarioQuestion update(ScenarioQuestion scenarioQuestion) {
        String sql = "UPDATE scenario_questions SET scenario_id = ?, question_id = ?, order_index = ? WHERE id = ?";
        jdbcTemplate.update(sql,
                scenarioQuestion.getScenarioId(),
                scenarioQuestion.getQuestionId(),
                scenarioQuestion.getOrderIndex(),
                scenarioQuestion.getId());
        return scenarioQuestion;
    }

    public List<ScenarioQuestion> findByScenarioId(long scenarioId) {
        String sql = "SELECT id, scenario_id, question_id, order_index FROM scenario_questions WHERE scenario_id = ? ORDER BY order_index ASC";
        return jdbcTemplate.query(sql, rowMapper, scenarioId);
    }

    public Optional<ScenarioQuestion> findByScenarioAndQuestion(long scenarioId, long questionId) {
        String sql = "SELECT id, scenario_id, question_id, order_index FROM scenario_questions WHERE scenario_id = ? AND question_id = ?";
        List<ScenarioQuestion> results = jdbcTemplate.query(sql, rowMapper, scenarioId, questionId);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public void deleteByScenarioId(long scenarioId) {
        String sql = "DELETE FROM scenario_questions WHERE scenario_id = ?";
        jdbcTemplate.update(sql, scenarioId);
    }

    public void deleteById(long id) {
        String sql = "DELETE FROM scenario_questions WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }
}

