package com.finance.expense_tracker;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ExpenseService {

    private final JdbcTemplate jdbcTemplate;

    public ExpenseService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ✅ SAVE
    public void saveExpense(Expense expense) {
        jdbcTemplate.update(
                "INSERT INTO expense(title, amount, category, date) VALUES (?, ?, ?, ?)",
                expense.getTitle(),
                expense.getAmount(),
                expense.getCategory(),
                expense.getDate()
        );
    }

    // ✅ GET ALL
    public List<Expense> getAllExpenses() {
        return jdbcTemplate.query(
                "SELECT * FROM expense",
                (rs, rowNum) -> new Expense(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getDouble("amount"),
                        rs.getString("category"),
                        rs.getDate("date").toLocalDate()
                )
        );
    }

    // ✅ DELETE
    public void deleteExpense(Long id) {
        jdbcTemplate.update("DELETE FROM expense WHERE id = ?", id);
    }

    // ✅ GET BY ID
    public Expense getExpenseById(Long id) {
        List<Expense> list = jdbcTemplate.query(
                "SELECT * FROM expense WHERE id = ?",
                (rs, rowNum) -> new Expense(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getDouble("amount"),
                        rs.getString("category"),
                        rs.getDate("date").toLocalDate()
                ),
                id
        );

        return list.isEmpty() ? null : list.get(0);
    }

    // ✅ UPDATE
    public void updateExpense(Long id, Expense expense) {
        jdbcTemplate.update(
                "UPDATE expense SET title=?, amount=?, category=?, date=? WHERE id=?",
                expense.getTitle(),
                expense.getAmount(),
                expense.getCategory(),
                expense.getDate(),
                id
        );
    }

    // ✅ ALERT SYSTEM (TOTAL)
    public String checkAlert() {
        Double total = jdbcTemplate.queryForObject(
                "SELECT SUM(amount) FROM expense",
                Double.class
        );

        if (total != null && total > 5000) {
            return "⚠ Warning: You have exceeded your budget!";
        } else {
            return "✅ Good! Your spending is under control.";
        }
    }

    // ✅ MONTHLY TOTAL
    public double getCurrentMonthTotal() {
        LocalDate now = LocalDate.now();

        return getAllExpenses().stream()
                .filter(e -> e.getDate() != null &&
                        e.getDate().getMonth() == now.getMonth() &&
                        e.getDate().getYear() == now.getYear())
                .mapToDouble(Expense::getAmount)
                .sum();
    }

    // ✅ CATEGORY SUMMARY
    public Map<String, Double> getCategorySummary() {
        return getAllExpenses().stream()
                .collect(Collectors.groupingBy(
                        Expense::getCategory,
                        Collectors.summingDouble(Expense::getAmount)
                ));
    }

    // ✅ CATEGORY ALERT
    public String checkCategoryAlert() {
        Map<String, Double> categoryMap = getCategorySummary();

        for (Map.Entry<String, Double> entry : categoryMap.entrySet()) {
            if (entry.getValue() > 2000) {
                return "⚠ High spending on " + entry.getKey() + "!";
            }
        }
        return null;
    }
}