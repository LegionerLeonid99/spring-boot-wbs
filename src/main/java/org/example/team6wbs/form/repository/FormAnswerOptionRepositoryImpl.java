package org.example.team6wbs.form.repository;

import org.example.team6wbs.form.model.FormAnswerOption;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class FormAnswerOptionRepositoryImpl implements FormAnswerOptionRepository {

    private final JdbcTemplate jdbcTemplate;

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

    public FormAnswerOptionRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<FormAnswerOption> findByQuestionIdAndText(Long questionId, String optionText) {
        String sql = "SELECT * FROM form_answer_options WHERE question_id = ? AND option_text = ?";
        List<FormAnswerOption> results = jdbcTemplate.query(sql, rowMapper, questionId, optionText);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    @Override
    public List<FormAnswerOption> findByQuestionId(Long questionId) {
        String sql = "SELECT * FROM form_answer_options WHERE question_id = ? ORDER BY option_text";
        return jdbcTemplate.query(sql, rowMapper, questionId);
    }

    @Override
    public List<FormAnswerOption> findAll() {
        String sql = "SELECT * FROM form_answer_options ORDER BY question_id, option_text";
        return jdbcTemplate.query(sql, rowMapper);
    }

    @Override
    public void updateWeight(Long questionId, String optionText, Long weight) {
        String sql = "UPDATE form_answer_options SET weight = ? WHERE question_id = ? AND option_text = ?";
        jdbcTemplate.update(sql, weight, questionId, optionText);
    }

    @Override
    public void insertOption(Long questionId, String optionText, Long weight) {
        String sql = "INSERT INTO form_answer_options (question_id, option_text, weight) VALUES (?, ?, ?)";
        jdbcTemplate.update(sql, questionId, optionText, weight);
    }

    @Override
    public FormAnswerOption save(FormAnswerOption option) {
        if (option.getId() == null) {
            String sql = "INSERT INTO form_answer_options (question_id, option_text, weight) VALUES (?, ?, ?)";
            jdbcTemplate.update(sql, option.getQuestionId(), option.getOptionText(), option.getWeight());
        } else {
            String sql = "UPDATE form_answer_options SET question_id = ?, option_text = ?, weight = ? WHERE id = ?";
            jdbcTemplate.update(sql, option.getQuestionId(), option.getOptionText(), option.getWeight(), option.getId());
        }
        return option;
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM form_answer_options WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    @Override
    public Optional<FormAnswerOption> findById(Long id) {
        String sql = "SELECT * FROM form_answer_options WHERE id = ?";
        List<FormAnswerOption> results = jdbcTemplate.query(sql, rowMapper, id);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }
}
