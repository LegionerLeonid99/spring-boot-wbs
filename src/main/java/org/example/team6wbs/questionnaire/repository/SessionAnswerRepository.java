package org.example.team6wbs.questionnaire.repository;

import org.example.team6wbs.questionnaire.entity.Answer;
import org.example.team6wbs.questionnaire.entity.Question;
import org.example.team6wbs.questionnaire.entity.Session;
import org.example.team6wbs.questionnaire.entity.SessionAnswer;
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
public class SessionAnswerRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<SessionAnswer> sessionAnswerRowMapper = (rs, rowNum) -> {
        SessionAnswer sessionAnswer = new SessionAnswer();
        sessionAnswer.setId(rs.getLong("id"));

        //Set session (minimal object with just ID)
        Session session = new Session();
        session.setId(rs.getLong("session_id"));
        sessionAnswer.setSession(session);

        //Set question (minimal object with just ID)
        Question question = new Question();
        question.setId(rs.getLong("question_id"));
        sessionAnswer.setQuestion(question);

        // Set answer (minimal object with just ID)
        Answer answer = new Answer();
        answer.setId(rs.getLong("answer_id"));
        sessionAnswer.setAnswer(answer);

        Timestamp answeredAt = rs.getTimestamp("answered_at");
        if (answeredAt != null) {
            sessionAnswer.setAnsweredAt(answeredAt.toLocalDateTime());
        }

        return sessionAnswer;
    };

    public SessionAnswerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public SessionAnswer save(SessionAnswer sessionAnswer) {
        if (sessionAnswer.getId() == null) {
            return insert(sessionAnswer);
        } else {
            return update(sessionAnswer);
        }
    }

    private SessionAnswer insert(SessionAnswer sessionAnswer) {
        String sql = "INSERT INTO session_answers (session_id, question_id, answer_id, answered_at) VALUES (?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        LocalDateTime now = LocalDateTime.now();
        if (sessionAnswer.getAnsweredAt() == null) {
            sessionAnswer.setAnsweredAt(now);
        }

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, sessionAnswer.getSession().getId());
            ps.setLong(2, sessionAnswer.getQuestion().getId());
            ps.setLong(3, sessionAnswer.getAnswer().getId());
            ps.setTimestamp(4, Timestamp.valueOf(sessionAnswer.getAnsweredAt()));
            return ps;
        }, keyHolder);

        sessionAnswer.setId(keyHolder.getKey().longValue());
        return sessionAnswer;
    }

    private SessionAnswer update(SessionAnswer sessionAnswer) {
        String sql = "UPDATE session_answers SET session_id = ?, question_id = ?, answer_id = ?, answered_at = ? WHERE id = ?";
        jdbcTemplate.update(sql,
                sessionAnswer.getSession().getId(),
                sessionAnswer.getQuestion().getId(),
                sessionAnswer.getAnswer().getId(),
                Timestamp.valueOf(sessionAnswer.getAnsweredAt()),
                sessionAnswer.getId());
        return sessionAnswer;
    }

    public Optional<SessionAnswer> findById(long id) {
        String sql = "SELECT id, session_id, question_id, answer_id, answered_at FROM session_answers WHERE id = ?";
        List<SessionAnswer> sessionAnswers = jdbcTemplate.query(sql, sessionAnswerRowMapper, id);
        return sessionAnswers.isEmpty() ? Optional.empty() : Optional.of(sessionAnswers.get(0));
    }

    public Optional<SessionAnswer> findBySessionAndQuestion(long sessionId, long questionId) {
        String sql = "SELECT id, session_id, question_id, answer_id, answered_at FROM session_answers WHERE session_id = ? AND question_id = ?";
        List<SessionAnswer> sessionAnswers = jdbcTemplate.query(sql, sessionAnswerRowMapper, sessionId, questionId);
        return sessionAnswers.isEmpty() ? Optional.empty() : Optional.of(sessionAnswers.get(0));
    }

    public Optional<SessionAnswer> findBySessionAndQuestion(Session session, Question question) {
        return findBySessionAndQuestion(session.getId(), question.getId());
    }

    public boolean existsBySessionAndQuestion(long sessionId, long questionId) {
        String sql = "SELECT count(*) FROM session_answers WHERE session_id = ? AND question_id = ?";
        Long count = jdbcTemplate.queryForObject(sql, Long.class, sessionId, questionId);
        return count != null && count > 0;
    }

    public List<SessionAnswer> findBySessionId(long sessionId) {
        String sql =  "SELECT id, session_id, question_id, answer_id, answered_at FROM session_answers WHERE session_id = ? ORDER BY answered_at ASC";
        return jdbcTemplate.query(sql, sessionAnswerRowMapper, sessionId);
    }

    public List<SessionAnswer> findAll(){
        String sql = "SELECT id, session_id, question_id, answer_id, answered_at FROM session_answers";
        return jdbcTemplate.query(sql, sessionAnswerRowMapper);
    }

    public void deleteById(long id) {
        String sql = "DELETE FROM session_answers WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    public void removeLastAnswerBySessionId(long sessionId) {
        String sql = "DELETE FROM session_answers WHERE session_id = ? ORDER BY answered_at DESC LIMIT 1";
        jdbcTemplate.update(sql, sessionId);
    }

    public Optional<SessionAnswer> findLastBySessionId(long sessionId) {
        String sql = "SELECT id, session_id, question_id, answer_id, answered_at FROM session_answers WHERE session_id = ? ORDER BY answered_at DESC LIMIT 1";
        List<SessionAnswer> results = jdbcTemplate.query(sql, sessionAnswerRowMapper, sessionId);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public void deleteByAnswerId(long answerId) {
        String sql = "DELETE FROM session_answers WHERE answer_id = ?";
        jdbcTemplate.update(sql, answerId);
    }

    public void deleteByQuestionId(long questionId) {
        String sql = "DELETE FROM session_answers WHERE question_id = ?";
        jdbcTemplate.update(sql, questionId);
    }

    public void deleteBySessionId(long sessionId) {
        String sql = "DELETE FROM session_answers WHERE session_id = ?";
        jdbcTemplate.update(sql, sessionId);
    }
}
