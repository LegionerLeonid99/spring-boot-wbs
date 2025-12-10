package org.example.team6wbs.questionnaire.repository;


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
public class SessionRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Session> sessionRowMapper = (rs, rowNum) -> {
        Session session = new Session();
        session.setId(rs.getLong("id"));
        session.setSessionType(Session.SessionType.valueOf(rs.getString("session_type")));

        // Note: User will be loaded separately if needed (lazy loading)
        // For now, we'll just store the user_id
        org.example.team6wbs.login.entity.User user = new org.example.team6wbs.login.entity.User();
        user.setId(rs.getLong("user_id"));
        session.setUser(user);

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            session.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            session.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        session.setIsCompleted(rs.getBoolean("is_completed"));

        Long initialWeight = rs.getLong("initial_weight");
        if (!rs.wasNull()) {
            session.setInitialWeight(initialWeight);
        }

        String educationMode = rs.getString("education_mode");
        if (!rs.wasNull() && educationMode != null) {
            session.setEducationMode(educationMode);
        }

        String educationCategory = rs.getString("education_category");
        if (!rs.wasNull() && educationCategory != null) {
            session.setEducationCategory(educationCategory);
        }

        Long educationScenarioId = rs.getLong("education_scenario_id");
        if (!rs.wasNull()) {
            session.setEducationScenarioId(educationScenarioId);
        }

        String currentProgressUrl = rs.getString("current_progress_url");
        if (!rs.wasNull() && currentProgressUrl != null) {
            session.setCurrentProgressUrl(currentProgressUrl);
        }

        return session;
    };

    public SessionRepository(JdbcTemplate jdbcTemplate) {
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
        String sql = "INSERT INTO sessions (session_type, user_id, created_at, updated_at, is_completed, initial_weight, education_mode, education_category, education_scenario_id, current_progress_url) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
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
            ps.setLong(2, session.getUser().getId());
            ps.setTimestamp(3, Timestamp.valueOf(session.getCreatedAt()));
            ps.setTimestamp(4, Timestamp.valueOf(session.getUpdatedAt()));
            ps.setBoolean(5, session.getIsCompleted() != null ? session.getIsCompleted() : false);
            if (session.getInitialWeight() != null) {
                ps.setLong(6, session.getInitialWeight());
            } else {
                ps.setNull(6, java.sql.Types.BIGINT);
            }
            if (session.getEducationMode() != null) {
                ps.setString(7, session.getEducationMode());
            } else {
                ps.setNull(7, java.sql.Types.VARCHAR);
            }
            if (session.getEducationCategory() != null) {
                ps.setString(8, session.getEducationCategory());
            } else {
                ps.setNull(8, java.sql.Types.VARCHAR);
            }
            if (session.getEducationScenarioId() != null) {
                ps.setLong(9, session.getEducationScenarioId());
            } else {
                ps.setNull(9, java.sql.Types.BIGINT);
            }
            if (session.getCurrentProgressUrl() != null) {
                ps.setString(10, session.getCurrentProgressUrl());
            } else {
                ps.setNull(10, java.sql.Types.VARCHAR);
            }
            return ps;
        }, keyHolder);

        session.setId(keyHolder.getKey().longValue());
        return session;
    }

    private Session update(Session session) {
        String sql = "UPDATE sessions SET session_type = ?, updated_at = ?, is_completed = ?, initial_weight = ?, education_mode = ?, education_category = ?, education_scenario_id = ?, current_progress_url = ? WHERE id = ?";
        LocalDateTime now = LocalDateTime.now();
        session.setUpdatedAt(now);

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, session.getSessionType().name());
            ps.setTimestamp(2, Timestamp.valueOf(session.getUpdatedAt()));
            ps.setBoolean(3, session.getIsCompleted() != null ? session.getIsCompleted() : false);
            if (session.getInitialWeight() != null) {
                ps.setLong(4, session.getInitialWeight());
            } else {
                ps.setNull(4, java.sql.Types.BIGINT);
            }
            if (session.getEducationMode() != null) {
                ps.setString(5, session.getEducationMode());
            } else {
                ps.setNull(5, java.sql.Types.VARCHAR);
            }
            if (session.getEducationCategory() != null) {
                ps.setString(6, session.getEducationCategory());
            } else {
                ps.setNull(6, java.sql.Types.VARCHAR);
            }
            if (session.getEducationScenarioId() != null) {
                ps.setLong(7, session.getEducationScenarioId());
            } else {
                ps.setNull(7, java.sql.Types.BIGINT);
            }
            if (session.getCurrentProgressUrl() != null) {
                ps.setString(8, session.getCurrentProgressUrl());
            } else {
                ps.setNull(8, java.sql.Types.VARCHAR);
            }
            ps.setLong(9, session.getId());
            return ps;
        });
        return session;
    }

    public Optional<Session> findById(long id) {
        String sql = "SELECT id, session_type, user_id, created_at, updated_at, is_completed, initial_weight, education_mode, education_category, education_scenario_id, current_progress_url FROM sessions WHERE id = ?";
        List<Session> sessions = jdbcTemplate.query(sql, sessionRowMapper, id);
        return sessions.isEmpty() ? Optional.empty() : Optional.of(sessions.get(0));
    }

    public List<Session> findAll() {
        String sql = "SELECT id, session_type, user_id, created_at, updated_at, is_completed, initial_weight, education_mode, education_category, education_scenario_id, current_progress_url FROM sessions";
        return jdbcTemplate.query(sql, sessionRowMapper);
    }

    public List<Session> findByUserId(Long userId) {
        String sql = "SELECT id, session_type, user_id, created_at, updated_at, is_completed, initial_weight, education_mode, education_category, education_scenario_id, current_progress_url FROM sessions WHERE user_id = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, sessionRowMapper, userId);
    }

    public List<Session> findBySessionType(Session.SessionType sessionType) {
        String sql = "SELECT id, session_type, user_id, created_at, updated_at, is_completed, initial_weight, education_mode, education_category, education_scenario_id, current_progress_url FROM sessions WHERE session_type = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, sessionRowMapper, sessionType.name());
    }

    public void deleteById(long id) {
        String sql = "DELETE FROM sessions WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }
}
