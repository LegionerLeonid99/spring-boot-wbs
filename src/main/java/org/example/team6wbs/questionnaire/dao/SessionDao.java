package org.example.team6wbs.questionnaire.dao;


import org.example.team6wbs.questionnaire.entity.Session;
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
public class SessionDao {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Session> sessionRowMapper = (rs, rowNum) -> {
        Session session = new Session();
        session.setId(rs.getLong("id"));
        session.setSessionType(Session.SessionType.valueOf(rs.getString("session_type")));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            session.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            session.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        session.setIsCompleted(rs.getBoolean("is_completed"));
        return session;
    };

    public SessionDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Session save(Session session) {
        if (session.getId() == null) {
            return insert(session);
        } else {
            return update(session);
        }
    }

    private Session insert(Session session) {
        String sql = "INSERT INTO sessions (session_type,created_at,updated_at, is_completed) VALUES (?,?,?,?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        LocalDateTime now = LocalDateTime.now();
        if(session.getCreatedAt() == null) {
            session.setCreatedAt(now);
        }
        if(session.getUpdatedAt() == null) {
            session.setUpdatedAt(now);
        }

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, session.getSessionType().name());
            ps.setTimestamp(2, Timestamp.valueOf(session.getCreatedAt()));
            ps.setTimestamp(3, Timestamp.valueOf(session.getUpdatedAt()));
            ps.setBoolean(4, session.getIsCompleted() != null ? session.getIsCompleted() : false);
            return ps;
        }, keyHolder);

        session.setId(keyHolder.getKey().longValue());
        return session;
    }

    private Session update(Session session) {
        String sql = "UPDATE sessions SET session_type = ?, updated_at = ?, is_completed = ? WHERE id = ?";
        LocalDateTime now = LocalDateTime.now();
        session.setUpdatedAt(now);

        jdbcTemplate.update(sql,
                            session.getSessionType().name(),
                            Timestamp.valueOf(session.getUpdatedAt()),
                            session.getIsCompleted() != null ? session.getIsCompleted() : false,
                            session.getId());
        return session;
    }

    public Optional<Session> findById(long id) {
        String sql = "SELECT id, session_type, created_at, updated_at, is_completed FROM sessions WHERE id = ?";
        List<Session> sessions = jdbcTemplate.query(sql, sessionRowMapper, id);
        return sessions.isEmpty() ? Optional.empty() : Optional.of(sessions.get(0));
    }

    public List<Session> findAll() {
        String sql = "SELECT id, session_type, created_at, updated_at, is_completed FROM sessions";
        return jdbcTemplate.query(sql, sessionRowMapper);
    }

    public void deleteById(long id) {
        String sql = "DELETE FROM sessions WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }
}
