package com.finance.expense_tracker.repository;

import com.finance.expense_tracker.model.SplitExpense;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class SplitExpenseRepository {

    private final JdbcTemplate jdbcTemplate;

    public SplitExpenseRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void insert(SplitExpense splitExpense) {
        jdbcTemplate.update(
                "INSERT INTO split_expense(user_id, title, total_amount, paid_by, participants_csv, created_at) VALUES (?, ?, ?, ?, ?, ?)",
                splitExpense.getUserId(),
                splitExpense.getTitle(),
                splitExpense.getTotalAmount(),
                splitExpense.getPaidBy(),
                splitExpense.getParticipantsCsv(),
                Timestamp.valueOf(LocalDateTime.now())
        );
    }

    public List<SplitExpense> findByUserId(long userId) {
        return jdbcTemplate.query(
                "SELECT id, user_id, title, total_amount, paid_by, participants_csv, created_at FROM split_expense WHERE user_id = ? ORDER BY created_at DESC, id DESC",
                this::mapRow,
                userId
        );
    }

    private SplitExpense mapRow(ResultSet rs, int rowNum) throws SQLException {
        SplitExpense row = new SplitExpense();
        row.setId(rs.getLong("id"));
        row.setUserId(rs.getLong("user_id"));
        row.setTitle(rs.getString("title"));
        row.setTotalAmount(rs.getDouble("total_amount"));
        row.setPaidBy(rs.getString("paid_by"));
        row.setParticipantsCsv(rs.getString("participants_csv"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        row.setCreatedAt(createdAt != null ? createdAt.toLocalDateTime() : null);
        return row;
    }
}
