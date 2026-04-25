package com.finance.expense_tracker.repository;

import com.finance.expense_tracker.model.CategoryBudget;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
public class CategoryBudgetRepository {

    private final JdbcTemplate jdbcTemplate;

    public CategoryBudgetRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<CategoryBudget> findByUserId(long userId) {
        return jdbcTemplate.query(
                "SELECT id, user_id, category, monthly_limit FROM category_budget WHERE user_id = ? ORDER BY category",
                this::mapRow,
                userId
        );
    }

    public double sumMonthlyLimits(long userId) {
        Double v = jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(monthly_limit), 0) FROM category_budget WHERE user_id = ?",
                Double.class,
                userId
        );
        return v != null ? v : 0d;
    }

    public Optional<Double> findMonthlyLimit(long userId, String category) {
        if (category == null || category.isBlank()) {
            return Optional.empty();
        }
        List<Double> rows = jdbcTemplate.query(
                """
                        SELECT monthly_limit FROM category_budget
                        WHERE user_id = ? AND LOWER(TRIM(category)) = LOWER(TRIM(?))
                        """,
                (rs, rn) -> rs.getDouble(1),
                userId,
                category
        );
        return rows.stream().findFirst();
    }

    private CategoryBudget mapRow(ResultSet rs, int rowNum) throws SQLException {
        CategoryBudget c = new CategoryBudget();
        c.setId(rs.getLong("id"));
        c.setUserId(rs.getLong("user_id"));
        c.setCategory(rs.getString("category"));
        c.setMonthlyLimit(rs.getDouble("monthly_limit"));
        return c;
    }
}
