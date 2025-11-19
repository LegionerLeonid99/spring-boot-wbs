package org.example.team6wbs.questionnaire.dao;

import org.example.team6wbs.questionnaire.entity.Question;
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
public class QuestionDao {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Question> questionRowMapper = (rs, rowNum) -> {
        Question question = new Question();
        question.setId(rs.getLong("id"));
        question.setText(rs.getString("text"));
        question.setIsFirstQuestion(rs.getBoolean("is_first_question"));
        return question;
    };

    public QuestionDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Question save(Question question) {
        if (question.getId() == null) {
            return insert(question);
        } else {
            return update(question);
        }
    }

    private Question insert(Question question) {
        String sql = "INSERT INTO questions (text, is_first_question) VALUES (?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, question.getText());
            ps.setBoolean(2, question.getIsFirstQuestion() != null  ? question.getIsFirstQuestion() : false);
            return ps;
        }, keyHolder);

        question.setId(keyHolder.getKey().longValue());
        return question;
    }

    public Question update(Question question) {
        String sql = "UPDATE questions SET text = ?, is_first_question = ? WHERE id = ?";
        jdbcTemplate.update(sql, question.getText(),
                            question.getIsFirstQuestion() != null ? question.getIsFirstQuestion() : false,
                            question.getId());
        return question;
    }

    public Optional<Question> findById(long id) {
        String sql = "SELECT id, text, is_first_question FROM questions WHERE id = ?";
        List<Question> questions = jdbcTemplate.query(sql, questionRowMapper, id);
        return questions.isEmpty() ? Optional.empty() : Optional.of(questions.get(0));
    }

    public Optional<Question> findByIsFirstQuestionTrue() {
        String sql = "SELECT id, text, is_first_question FROM questions WHERE is_first_question = true LIMIT 1";
        List<Question> questions = jdbcTemplate.query(sql, questionRowMapper);
        return questions.isEmpty() ? Optional.empty() : Optional.of(questions.get(0));
    }

    public List<Question> findAll() {
        String sql = "SELECT id, text, is_first_question FROM questions";
        return jdbcTemplate.query(sql, questionRowMapper);
    }

    public long count() {
        String sql = "SELECT count(*) FROM questions";
        Long count = jdbcTemplate.queryForObject(sql, Long.class);
        return count != null ? count : 0;
    }

    public void deleteById(long id) {
        String sql = "DELETE FROM questions WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }
}
