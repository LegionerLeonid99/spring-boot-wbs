package org.example.team6wbs.questionnaire.repository;

import org.example.team6wbs.questionnaire.entity.Answer;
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
public class AnswerRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Answer> answerRowMapper = (rs, rowNum) -> {
        Answer answer = new Answer();
        answer.setId(rs.getLong("id"));
        answer.setText(rs.getString("text"));

        // Set question ID (will need to be loaded separately if full object needed)
        Long questionId = rs.getLong("question_id");
        if (!rs.wasNull()) {
            //Create a minimal Question object with the ID
            Question question =
                    new Question();
            question.setId(questionId);
            answer.setQuestion(question);
        }

        //Set next question ID (will need to be loaded separately if full object needed)
        Long nextQuestionId = rs.getLong("next_question_id");
        if (!rs.wasNull()) {
            Question nextQuestion = new Question();
            nextQuestion.setId(nextQuestionId);
            answer.setNextQuestion(nextQuestion);
        }

        Long weight = rs.getLong("weight");
        if (!rs.wasNull()) {
            answer.setWeight(weight);
        }

        String endMessage = rs.getString("end_message");
        if (!rs.wasNull()) {
            answer.setEndMessage(endMessage);
        }

        return answer;
    };

    public AnswerRepository(JdbcTemplate jdbcTemplate) { this.jdbcTemplate = jdbcTemplate; }


    public Answer save(Answer answer) {
        // Check if answer already exists
        Optional<Answer> existing = findByQuestionIdAndText(answer.getQuestionId(), answer.getText());
        if (existing.isPresent()) {
            return existing.get();
        }

        if (answer.getId() == null) {
            return insert(answer);
        } else {
            return update(answer);
        }
    }

    private Answer insert(Answer answer) {
        String sql = "INSERT INTO answers (text, question_id, next_question_id, weight, end_message) VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, answer.getText());
            if(answer.getQuestion() != null && answer.getQuestion().getId() != null) {
                ps.setLong(2, answer.getQuestion().getId());
            } else {
                ps.setNull(2, java.sql.Types.BIGINT);
            }
            if (answer.getNextQuestion() != null && answer.getNextQuestion().getId() != null) {
                ps.setLong(3, answer.getNextQuestion().getId());
            } else {
                ps.setNull(3, java.sql.Types.BIGINT);
            }
            if (answer.getWeight() != null) {
                ps.setLong(4, answer.getWeight());
            } else {
                ps.setNull(4, java.sql.Types.BIGINT);
            }
            if (answer.getEndMessage() != null) {
                ps.setString(5, answer.getEndMessage());
            } else {
                ps.setNull(5, java.sql.Types.VARCHAR);
            }
            return ps;
        }, keyHolder);

        answer.setId(keyHolder.getKey().longValue());
        return answer;
    }

    private Answer update(Answer answer) {
        String sql = "UPDATE answers SET text = ?, question_id = ?, next_question_id = ?, weight = ?, end_message = ? WHERE id = ?";
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, answer.getText());
            if(answer.getQuestion() != null && answer.getQuestion().getId() != null) {
                ps.setLong(2, answer.getQuestion().getId());
            } else {
                ps.setNull(2, java.sql.Types.BIGINT);
            }
            if (answer.getNextQuestion() != null && answer.getNextQuestion().getId() != null) {
                ps.setLong(3, answer.getNextQuestion().getId());
            } else {
                ps.setNull(3, java.sql.Types.BIGINT);
            }
            if (answer.getWeight() != null) {
                ps.setLong(4, answer.getWeight());
            } else {
                ps.setNull(4, java.sql.Types.BIGINT);
            }
            if (answer.getEndMessage() != null) {
                ps.setString(5, answer.getEndMessage());
            } else {
                ps.setNull(5, java.sql.Types.VARCHAR);
            }
            ps.setLong(6, answer.getId());
            return ps;
        });
        return answer;
    }

    // Used by the form controller
    public Optional<Answer> findByQuestionIdAndText(Long questionId, String text) {
        String sql = "SELECT * FROM answers WHERE question_id = ? AND text = ?";
        List<Answer> results = jdbcTemplate.query(sql, answerRowMapper, questionId, text);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public Optional<Answer> findById(Long id) {
        String sql = "SELECT id, text, question_id, next_question_id, weight, end_message FROM answers WHERE id = ?";
        List<Answer> answers = jdbcTemplate.query(sql, answerRowMapper, id);
        return answers.isEmpty() ? Optional.empty() : Optional.of(answers.get(0));
    }

    public List<Answer> findByQuestionId(long questionId) {
        String sql = "SELECT id, text, question_id, next_question_id, weight, end_message FROM answers WHERE question_id = ?";
        return jdbcTemplate.query(sql, answerRowMapper, questionId);
    }

    public List<Answer> findAll() {
        String sql = "SELECT id, text, question_id, next_question_id, weight, end_message FROM answers";
        return jdbcTemplate.query(sql, answerRowMapper);
    }

    public List<Answer> findByNextQuestionId(long nextQuestionId) {
        String sql = "SELECT id, text, question_id, next_question_id, weight, end_message FROM answers WHERE next_question_id = ?";
        return jdbcTemplate.query(sql, answerRowMapper, nextQuestionId);
    }

    public void unlinkNextQuestion(long answerId) {
        String sql = "UPDATE answers SET next_question_id = NULL WHERE id = ?";
        jdbcTemplate.update(sql, answerId);
    }

    public void unlinkNextQuestionByNextQuestionId(long nextQuestionId) {
        String sql = "UPDATE answers SET next_question_id = NULL WHERE next_question_id = ?";
        jdbcTemplate.update(sql, nextQuestionId);
    }

    public void deleteById(long id) {
        String sql = "DELETE FROM answers WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    // Delete all answers - used for testing purposes
    public void deleteAll() {
    }
}
