package com.finance.expense_tracker.repository;

import com.finance.expense_tracker.model.FeedbackSubmission;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class FeedbackRepository {

    private final JdbcTemplate jdbcTemplate;

    public FeedbackRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void insert(FeedbackSubmission submission) {
        jdbcTemplate.update(
                "INSERT INTO feedback_submission(user_id, submitter_name, submitter_email, role_type, priority, message, created_at) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
                submission.getUserId(),
                submission.getSubmitterName(),
                submission.getSubmitterEmail(),
                submission.getRoleType(),
                submission.getPriority(),
                submission.getMessage(),
                Timestamp.valueOf(LocalDateTime.now())
        );
    }

    public List<FeedbackSubmission> findByUserId(long userId) {
        return jdbcTemplate.query(
                "SELECT id, user_id, submitter_name, submitter_email, role_type, priority, message, created_at " +
                        "FROM feedback_submission WHERE user_id = ? ORDER BY created_at DESC, id DESC",
                this::mapRow,
                userId
        );
    }

    public long countByUserId(long userId) {
        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM feedback_submission WHERE user_id = ?",
                Long.class,
                userId
        );
        return count != null ? count : 0L;
    }

    public Map<String, Long> priorityCounts(long userId) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT priority, COUNT(*) AS cnt FROM feedback_submission WHERE user_id = ? GROUP BY priority",
                userId
        );
        if (rows == null || rows.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, Long> counts = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            Object priority = row.get("priority");
            Object count = row.get("cnt");
            if (priority != null && count instanceof Number number) {
                counts.put(String.valueOf(priority), number.longValue());
            }
        }
        return counts;
    }

    private FeedbackSubmission mapRow(ResultSet rs, int rowNum) throws SQLException {
        FeedbackSubmission submission = new FeedbackSubmission();
        submission.setId(rs.getLong("id"));
        submission.setUserId(rs.getLong("user_id"));
        submission.setSubmitterName(rs.getString("submitter_name"));
        submission.setSubmitterEmail(rs.getString("submitter_email"));
        submission.setRoleType(rs.getString("role_type"));
        submission.setPriority(rs.getString("priority"));
        submission.setMessage(rs.getString("message"));
        Timestamp timestamp = rs.getTimestamp("created_at");
        submission.setCreatedAt(timestamp != null ? timestamp.toLocalDateTime() : null);
        return submission;
    }
}
