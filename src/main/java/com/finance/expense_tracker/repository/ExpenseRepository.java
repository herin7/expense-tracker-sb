package com.finance.expense_tracker.repository;

import com.finance.expense_tracker.model.Expense;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Repository
public class ExpenseRepository {

    private final JdbcTemplate jdbcTemplate;

    public ExpenseRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void insert(Expense expense) {
        long uid = expense.getUserId() <= 0 ? 1L : expense.getUserId();
        jdbcTemplate.update(
                "INSERT INTO expense(user_id, title, amount, category, date) VALUES (?, ?, ?, ?, ?)",
                uid,
                expense.getTitle(),
                expense.getAmount(),
                expense.getCategory(),
                expense.getDate()
        );
    }

    public List<Expense> findAll() {
        return jdbcTemplate.query(
                "SELECT id, user_id, title, amount, category, date FROM expense ORDER BY date DESC, id DESC",
                this::mapRow
        );
    }

    public List<Expense> findByUserId(long userId) {
        return jdbcTemplate.query(
                "SELECT id, user_id, title, amount, category, date FROM expense WHERE user_id = ? ORDER BY date DESC, id DESC",
                this::mapRow,
                userId
        );
    }

    public Optional<Expense> findById(long id) {
        List<Expense> list = jdbcTemplate.query(
                "SELECT id, user_id, title, amount, category, date FROM expense WHERE id = ?",
                this::mapRow,
                id
        );
        return list.stream().findFirst();
    }

    public Optional<Expense> findByIdAndUserId(long id, long userId) {
        List<Expense> list = jdbcTemplate.query(
                "SELECT id, user_id, title, amount, category, date FROM expense WHERE id = ? AND user_id = ?",
                this::mapRow,
                id,
                userId
        );
        return list.stream().findFirst();
    }

    public int deleteById(long id) {
        return jdbcTemplate.update("DELETE FROM expense WHERE id = ?", id);
    }

    public int deleteByIdAndUserId(long id, long userId) {
        return jdbcTemplate.update("DELETE FROM expense WHERE id = ? AND user_id = ?", id, userId);
    }

    public int update(long id, Expense expense) {
        return jdbcTemplate.update(
                "UPDATE expense SET user_id=?, title=?, amount=?, category=?, date=? WHERE id=?",
                expense.getUserId(),
                expense.getTitle(),
                expense.getAmount(),
                expense.getCategory(),
                expense.getDate(),
                id
        );
    }

    public int updateForUser(long id, long userId, Expense expense) {
        return jdbcTemplate.update(
                "UPDATE expense SET title=?, amount=?, category=?, date=? WHERE id=? AND user_id=?",
                expense.getTitle(),
                expense.getAmount(),
                expense.getCategory(),
                expense.getDate(),
                id,
                userId
        );
    }

    public List<Long> distinctUserIds() {
        List<Long> list = jdbcTemplate.queryForList("SELECT DISTINCT user_id FROM expense", Long.class);
        return list != null ? list : Collections.emptyList();
    }

    private Expense mapRow(ResultSet rs, int rowNum) throws SQLException {
        LocalDate date = rs.getDate("date") != null ? rs.getDate("date").toLocalDate() : null;
        return new Expense(
                rs.getLong("id"),
                rs.getLong("user_id"),
                rs.getString("title"),
                rs.getDouble("amount"),
                rs.getString("category"),
                date
        );
    }
}
