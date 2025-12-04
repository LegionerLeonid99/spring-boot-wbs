package org.example.team6wbs.questionnaire.repository;

import org.example.team6wbs.questionnaire.entity.Scenario;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class ScenarioRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Scenario> scenarioRowMapper = (rs, rowNum) -> {
        Scenario scenario = new Scenario();
        scenario.setId(rs.getLong("id"));
        scenario.setTitle(rs.getString("title"));
        scenario.setCategory(rs.getString("category"));
        scenario.setScenarioText(rs.getString("scenario_text"));
        scenario.setIsPublished(rs.getBoolean("is_published"));
        scenario.setComplexityResult(rs.getString("complexity_result"));
        scenario.setOverallFeedback(rs.getString("overall_feedback"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            scenario.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            scenario.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        return scenario;
    };

    public ScenarioRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Scenario save(Scenario scenario) {
        if (scenario.getId() == null) {
            return insert(scenario);
        } else {
            return update(scenario);
        }
    }

    private Scenario insert(Scenario scenario) {
        String sql = "INSERT INTO scenarios (title, category, scenario_text, is_published, complexity_result, overall_feedback, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        LocalDateTime now = LocalDateTime.now();
        if (scenario.getCreatedAt() == null) {
            scenario.setCreatedAt(now);
        }
        if (scenario.getUpdatedAt() == null) {
            scenario.setUpdatedAt(now);
        }

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, scenario.getTitle());
            ps.setString(2, scenario.getCategory());
            ps.setString(3, scenario.getScenarioText());
            ps.setBoolean(4, scenario.getIsPublished() != null ? scenario.getIsPublished() : false);
            ps.setString(5, scenario.getComplexityResult());
            ps.setString(6, scenario.getOverallFeedback());
            ps.setTimestamp(7, Timestamp.valueOf(scenario.getCreatedAt()));
            ps.setTimestamp(8, Timestamp.valueOf(scenario.getUpdatedAt()));
            return ps;
        }, keyHolder);

        scenario.setId(keyHolder.getKey().longValue());
        return scenario;
    }

    private Scenario update(Scenario scenario) {
        String sql = "UPDATE scenarios SET title = ?, category = ?, scenario_text = ?, is_published = ?, complexity_result = ?, overall_feedback = ?, updated_at = ? WHERE id = ?";
        LocalDateTime now = LocalDateTime.now();
        scenario.setUpdatedAt(now);

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, scenario.getTitle());
            ps.setString(2, scenario.getCategory());
            ps.setString(3, scenario.getScenarioText());
            ps.setBoolean(4, scenario.getIsPublished() != null ? scenario.getIsPublished() : false);
            ps.setString(5, scenario.getComplexityResult());
            ps.setString(6, scenario.getOverallFeedback());
            ps.setTimestamp(7, Timestamp.valueOf(scenario.getUpdatedAt()));
            ps.setLong(8, scenario.getId());
            return ps;
        });
        return scenario;
    }

    public Optional<Scenario> findById(long id) {
        String sql = "SELECT id, title, category, scenario_text, is_published, complexity_result, overall_feedback, created_at, updated_at FROM scenarios WHERE id = ?";
        List<Scenario> scenarios = jdbcTemplate.query(sql, scenarioRowMapper, id);
        return scenarios.isEmpty() ? Optional.empty() : Optional.of(scenarios.get(0));
    }

    public List<Scenario> findAll() {
        String sql = "SELECT id, title, category, scenario_text, is_published, complexity_result, overall_feedback, created_at, updated_at FROM scenarios ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, scenarioRowMapper);
    }

    public List<Scenario> findByCategory(String category) {
        String sql = "SELECT id, title, category, scenario_text, is_published, complexity_result, overall_feedback, created_at, updated_at FROM scenarios WHERE category = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, scenarioRowMapper, category);
    }

    public List<Scenario> findPublishedByCategory(String category) {
        String sql = "SELECT id, title, category, scenario_text, is_published, complexity_result, overall_feedback, created_at, updated_at FROM scenarios WHERE category = ? AND is_published = TRUE ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, scenarioRowMapper, category);
    }

    public List<Scenario> findPublished() {
        String sql = "SELECT id, title, category, scenario_text, is_published, complexity_result, overall_feedback, created_at, updated_at FROM scenarios WHERE is_published = TRUE ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, scenarioRowMapper);
    }

    public void deleteById(long id) {
        String sql = "DELETE FROM scenarios WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }
}

