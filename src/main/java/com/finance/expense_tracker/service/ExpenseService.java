package com.finance.expense_tracker.service;

import com.finance.expense_tracker.model.Expense;
import com.finance.expense_tracker.repository.ExpenseRepository;
import com.finance.expense_tracker.security.CurrentUserService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ExpenseService {

    public static final long DEFAULT_USER_ID = 1L;

    private final ExpenseRepository expenseRepository;
    private final AlertOrchestrationService alertOrchestrationService;
    private final CurrentUserService currentUserService;

    public ExpenseService(
            ExpenseRepository expenseRepository,
            AlertOrchestrationService alertOrchestrationService,
            CurrentUserService currentUserService
    ) {
        this.expenseRepository = expenseRepository;
        this.alertOrchestrationService = alertOrchestrationService;
        this.currentUserService = currentUserService;
    }

    public void saveExpense(Expense expense) {
        long uid = currentUserService.getUserIdOrThrow();
        expense.setUserId(uid);
        expenseRepository.insert(expense);
        alertOrchestrationService.onExpenseDataChanged(uid, true);
    }

    public List<Expense> getAllExpenses() {
        return getAllExpenses(currentUserService.getUserIdOrThrow());
    }

    public List<Expense> getAllExpenses(long userId) {
        return expenseRepository.findByUserId(userId);
    }

    public void deleteExpense(long id) {
        long uid = currentUserService.getUserIdOrThrow();
        if (expenseRepository.deleteByIdAndUserId(id, uid) > 0) {
            alertOrchestrationService.onExpenseDataChanged(uid, true);
        }
    }

    public Expense getExpenseById(long id) {
        return expenseRepository.findByIdAndUserId(id, currentUserService.getUserIdOrThrow()).orElse(null);
    }

    public void updateExpense(long id, Expense expense) {
        long uid = currentUserService.getUserIdOrThrow();
        expense.setUserId(uid);
        if (expenseRepository.updateForUser(id, uid, expense) > 0) {
            alertOrchestrationService.onExpenseDataChanged(uid, true);
        }
    }

    public double getCurrentMonthTotal() {
        return getCurrentMonthTotal(currentUserService.getUserIdOrThrow());
    }

    public double getCurrentMonthTotal(long userId) {
        LocalDate now = LocalDate.now();
        return getAllExpenses(userId).stream()
                .filter(e -> e.getDate() != null
                        && e.getDate().getMonth() == now.getMonth()
                        && e.getDate().getYear() == now.getYear())
                .mapToDouble(Expense::getAmount)
                .sum();
    }

    public Map<String, Double> getCategorySummary() {
        return getCategorySummary(currentUserService.getUserIdOrThrow());
    }

    public Map<String, Double> getCategorySummary(long userId) {
        return getAllExpenses(userId).stream()
                .filter(e -> e.getCategory() != null && !e.getCategory().isBlank())
                .collect(Collectors.groupingBy(Expense::getCategory, Collectors.summingDouble(Expense::getAmount)));
    }

    public Map<String, Double> getCategorySummaryForMonth(LocalDate month) {
        return getCategorySummaryForMonth(currentUserService.getUserIdOrThrow(), month);
    }

    public Map<String, Double> getCategorySummaryForMonth(long userId, LocalDate month) {
        return getAllExpenses(userId).stream()
                .filter(e -> e.getDate() != null
                        && e.getDate().getMonth() == month.getMonth()
                        && e.getDate().getYear() == month.getYear())
                .filter(e -> e.getCategory() != null && !e.getCategory().isBlank())
                .collect(Collectors.groupingBy(Expense::getCategory, Collectors.summingDouble(Expense::getAmount)));
    }
}
