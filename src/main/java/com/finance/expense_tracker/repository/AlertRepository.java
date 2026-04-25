package com.finance.expense_tracker.repository;

import com.finance.expense_tracker.model.AlertRecord;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
public class AlertRepository {

    private final JdbcTemplate jdbcTemplate;

    public AlertRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long insert(AlertRecord alert) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        LocalDateTime created = alert.getCreatedAt() != null ? alert.getCreatedAt() : LocalDateTime.now();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    """
                            INSERT INTO alert_record(user_id, alert_type, severity, message, payload, created_at, email_sent, acknowledged)
                            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                            """,
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setLong(1, alert.getUserId());
            ps.setString(2, alert.getAlertType());
            ps.setString(3, alert.getSeverity());
            ps.setString(4, alert.getMessage());
            ps.setString(5, alert.getPayload());
            ps.setTimestamp(6, Timestamp.valueOf(created));
            ps.setBoolean(7, alert.isEmailSent());
            ps.setBoolean(8, alert.isAcknowledged());
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        return key != null ? key.longValue() : 0L;
    }

    public boolean existsSimilarRecent(String alertType, String message, int hours, long userId) {
        LocalDateTime since = LocalDateTime.now().minusHours(hours);
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM alert_record WHERE user_id = ? AND alert_type = ? AND message = ? AND created_at > ?",
                Integer.class,
                userId,
                alertType,
                message,
                Timestamp.valueOf(since)
        );
        return count != null && count > 0;
    }

    public List<AlertRecord> findRecent(int limit) {
        return jdbcTemplate.query(
                "SELECT * FROM alert_record ORDER BY created_at DESC LIMIT ?",
                this::mapRow,
                limit
        );
    }

    public List<AlertRecord> findRecentByUser(long userId, int limit) {
        return jdbcTemplate.query(
                "SELECT * FROM alert_record WHERE user_id = ? ORDER BY created_at DESC LIMIT ?",
                this::mapRow,
                userId,
                limit
        );
    }

    public List<AlertRecord> findUnacknowledged() {
        return jdbcTemplate.query(
                "SELECT * FROM alert_record WHERE acknowledged = FALSE ORDER BY created_at DESC",
                this::mapRow
        );
    }

    public List<AlertRecord> findUnacknowledgedByUser(long userId) {
        return jdbcTemplate.query(
                "SELECT * FROM alert_record WHERE user_id = ? AND acknowledged = FALSE ORDER BY created_at DESC",
                this::mapRow,
                userId
        );
    }

    public void acknowledge(long id) {
        jdbcTemplate.update("UPDATE alert_record SET acknowledged = TRUE WHERE id = ?", id);
    }

    public int acknowledgeForUser(long id, long userId) {
        return jdbcTemplate.update("UPDATE alert_record SET acknowledged = TRUE WHERE id = ? AND user_id = ?", id, userId);
    }

    public void markEmailSent(long id) {
        jdbcTemplate.update("UPDATE alert_record SET email_sent = TRUE WHERE id = ?", id);
    }

    public Optional<AlertRecord> findById(long id) {
        List<AlertRecord> rows = jdbcTemplate.query("SELECT * FROM alert_record WHERE id = ?", this::mapRow, id);
        return rows.stream().findFirst();
    }

    private AlertRecord mapRow(ResultSet rs, int rowNum) throws SQLException {
        AlertRecord a = new AlertRecord();
        a.setId(rs.getLong("id"));
        a.setUserId(rs.getLong("user_id"));
        a.setAlertType(rs.getString("alert_type"));
        a.setSeverity(rs.getString("severity"));
        a.setMessage(rs.getString("message"));
        a.setPayload(rs.getString("payload"));
        Timestamp ts = rs.getTimestamp("created_at");
        a.setCreatedAt(ts != null ? ts.toLocalDateTime() : null);
        a.setEmailSent(rs.getBoolean("email_sent"));
        a.setAcknowledged(rs.getBoolean("acknowledged"));
        return a;
    }
}
