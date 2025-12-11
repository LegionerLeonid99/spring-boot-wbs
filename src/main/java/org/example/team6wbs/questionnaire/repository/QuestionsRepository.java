package org.example.team6wbs.questionnaire.repository;

import org.example.team6wbs.questionnaire.entity.Question;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.List;
import java.util.Optional;


@Repository
public class QuestionsRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Question> questionRowMapper = (rs, rowNum) -> {
        Question question = new Question();
        question.setId(rs.getLong("id"));
        question.setText(rs.getString("text"));
        question.setIsFirstQuestion(rs.getBoolean("is_first_question"));

        String suggestion = rs.getString("suggestion");
        if(!rs.wasNull()) {
            question.setSuggestion(suggestion);
        }

        String category = rs.getString("category");
        if(!rs.wasNull()) {
            question.setCategory(category);
        }

        String informationPoint = rs.getString("information_point");
        if(!rs.wasNull()) {
            question.setInformationPoint(informationPoint);
        }

        String imagePath = rs.getString("image_path");
        if(!rs.wasNull()) {
            question.setImagePath(imagePath);
        }

        return question;
    };

    public QuestionsRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<Question> findByTextAndCategory(String text, String category) {
        String sql = "SELECT * FROM questions WHERE text = ? AND (category = ? OR (category IS NULL AND ? IS NULL))";
        List<Question> results = jdbcTemplate.query(sql, questionRowMapper, text, category, category);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public Question save(Question question) {
        // Check if question already exists
        Optional<Question> existing = findByTextAndCategory(question.getText(), question.getCategory());
        if (existing.isPresent()) {
            // Return existing question instead of inserting duplicate
            return existing.get();
        }

        if (question.getId() == null) {
            return insert(question);
        } else {
            return update(question);
        }
    }

    private Question insert(Question question) {
        String sql = "INSERT INTO questions (text, is_first_question, suggestion, category, information_point, image_path) VALUES (?, ?, ?, ?, ?, ?)";
        // Insert question and retrieve generated ID
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, question.getText());
            ps.setBoolean(2, question.getIsFirstQuestion() != null  ? question.getIsFirstQuestion() : false);
            if (question.getSuggestion() != null) {
                ps.setString(3, question.getSuggestion());
            } else {
                ps.setNull(3, java.sql.Types.VARCHAR);
            }
            if (question.getCategory() != null) {
                ps.setString(4, question.getCategory());
            } else {
                ps.setNull(4, java.sql.Types.VARCHAR);
            }
            if (question.getInformationPoint() != null) {
                ps.setString(5, question.getInformationPoint());
            } else {
                ps.setNull(5, java.sql.Types.VARCHAR);
            }
            if (question.getImagePath() != null) {
                ps.setString(6, question.getImagePath());
            } else {
                ps.setNull(6, java.sql.Types.VARCHAR);
            }
            return ps;
        }, keyHolder);

        question.setId(keyHolder.getKey().longValue());
        return question;
    }

    public Question update(Question question) {
        String sql = "UPDATE questions SET text = ?, is_first_question = ?, suggestion = ?, category = ?, information_point = ?, image_path = ? WHERE id = ?";
        jdbcTemplate.update( connection -> {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, question.getText());
            ps.setBoolean(2, question.getIsFirstQuestion() != null ? question.getIsFirstQuestion() : false);
            if (question.getSuggestion() != null) {
                ps.setString(3, question.getSuggestion());
            } else {
                ps.setNull(3, java.sql.Types.VARCHAR);
            }
            if (question.getCategory() != null) {
                ps.setString(4, question.getCategory());
            } else {
                ps.setNull(4, java.sql.Types.VARCHAR);
            }
            if (question.getInformationPoint() != null) {
                ps.setString(5, question.getInformationPoint());
            } else {
                ps.setNull(5, java.sql.Types.VARCHAR);
            }
            if (question.getImagePath() != null) {
                ps.setString(6, question.getImagePath());
            } else {
                ps.setNull(6, java.sql.Types.VARCHAR);
            }
            ps.setLong(7, question.getId());
            return ps;
        });
        return question;
    }

    public Optional<Question> findById(long id) {
        String sql = "SELECT id, text, is_first_question, suggestion, category, information_point, image_path FROM questions WHERE id = ?";
        List<Question> questions = jdbcTemplate.query(sql, questionRowMapper, id);
        return questions.isEmpty() ? Optional.empty() : Optional.of(questions.get(0));
    }

    public Optional<Question> findByIsFirstQuestionTrue() {
        String sql = "SELECT id, text, is_first_question, suggestion, category, information_point, image_path FROM questions WHERE is_first_question = true LIMIT 1";
        List<Question> questions = jdbcTemplate.query(sql, questionRowMapper);
        return questions.stream().findFirst();
    }

    public List<Question> findAll() {
        String sql = "SELECT id, text, is_first_question, suggestion, category, information_point, image_path FROM questions";
        return jdbcTemplate.query(sql, questionRowMapper);
    }

    public List<Question> findByCategory(String category) {
        String sql = "SELECT id, text, is_first_question, suggestion, category, information_point, image_path FROM questions WHERE category = ?";
        return jdbcTemplate.query(sql, questionRowMapper, category);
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

    // For test purposes only
    public void deleteAll() {
    }
}
