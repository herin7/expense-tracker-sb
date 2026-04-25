package com.finance.expense_tracker.repository;

import com.finance.expense_tracker.model.BudgetRule;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class BudgetRuleRepository {

    private final JdbcTemplate jdbcTemplate;

    public BudgetRuleRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<BudgetRule> findAllActive() {
        return jdbcTemplate.query(
                "SELECT * FROM budget_rule WHERE active = TRUE ORDER BY id",
                this::mapRow
        );
    }

    private BudgetRule mapRow(ResultSet rs, int rowNum) throws SQLException {
        BudgetRule r = new BudgetRule();
        r.setId(rs.getLong("id"));
        r.setName(rs.getString("name"));
        r.setRuleType(rs.getString("rule_type"));
        r.setCategory(rs.getString("category"));
        r.setLimitAmount(rs.getDouble("limit_amount"));
        r.setActive(rs.getBoolean("active"));
        return r;
    }
}
