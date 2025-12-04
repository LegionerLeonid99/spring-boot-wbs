package org.example.team6wbs.form.repository;

import org.example.team6wbs.form.model.FormAnswerOption;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for accessing form answer options and their associated weights.
 * Used to calculate initial complexity scores from form responses.
 */
@Repository
public class FormAnswerOptionRepository {

    private final JdbcTemplate jdbcTemplate;

    public FormAnswerOptionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<FormAnswerOption> rowMapper = (rs, rowNum) -> {
        FormAnswerOption option = new FormAnswerOption();
        option.setId(rs.getLong("id"));
        option.setQuestionId(rs.getLong("question_id"));
        option.setOptionText(rs.getString("option_text"));
        Long weight = rs.getLong("weight");
        if (!rs.wasNull()) {
            option.setWeight(weight);
        }
        return option;
    };

    /**
     * Find a form answer option by question ID and option text.
     * Used to lookup the weight for a specific answer.
     *
     * @param questionId The form question ID
     * @param optionText The answer option text
     * @return Optional containing the matching FormAnswerOption if found
     */
    public Optional<FormAnswerOption> findByQuestionIdAndText(Long questionId, String optionText) {
        String sql = "SELECT * FROM form_answer_options WHERE question_id = ? AND option_text = ?";
        List<FormAnswerOption> results = jdbcTemplate.query(sql, rowMapper, questionId, optionText);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    /**
     * Find all form answer options for a specific question.
     *
     * @param questionId The form question ID
     * @return List of all answer options for the question
     */
    public List<FormAnswerOption> findByQuestionId(Long questionId) {
        String sql = "SELECT * FROM form_answer_options WHERE question_id = ? ORDER BY option_text";
        return jdbcTemplate.query(sql, rowMapper, questionId);
    }

    /**
     * Find all form answer options in the system.
     *
     * @return List of all form answer options
     */
    public List<FormAnswerOption> findAll() {
        String sql = "SELECT * FROM form_answer_options ORDER BY question_id, option_text";
        return jdbcTemplate.query(sql, rowMapper);
    }
}

