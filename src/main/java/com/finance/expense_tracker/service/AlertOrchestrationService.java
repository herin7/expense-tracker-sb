package com.finance.expense_tracker.service;

import com.finance.expense_tracker.model.AlertRecord;
import com.finance.expense_tracker.model.BudgetRule;
import com.finance.expense_tracker.model.Expense;
import com.finance.expense_tracker.repository.AlertRepository;
import com.finance.expense_tracker.repository.BudgetRuleRepository;
import com.finance.expense_tracker.repository.ExpenseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AlertOrchestrationService {

    private static final Logger log = LoggerFactory.getLogger(AlertOrchestrationService.class);

    public static final String SEVERITY_INFO = "INFO";
    public static final String SEVERITY_WARN = "WARN";
    public static final String SEVERITY_CRITICAL = "CRITICAL";

    private final ExpenseRepository expenseRepository;
    private final BudgetRuleRepository budgetRuleRepository;
    private final AlertRepository alertRepository;
    private final EmailService emailService;

    public AlertOrchestrationService(
            ExpenseRepository expenseRepository,
            BudgetRuleRepository budgetRuleRepository,
            AlertRepository alertRepository,
            EmailService emailService
    ) {
        this.expenseRepository = expenseRepository;
        this.budgetRuleRepository = budgetRuleRepository;
        this.alertRepository = alertRepository;
        this.emailService = emailService;
    }

    public void onExpenseDataChanged(long userId, boolean allowEmail) {
        evaluateAndPersistAlerts(userId);
        if (allowEmail && emailService.isEnabled()) {
            dispatchEmailForCritical(userId);
        }
    }

    public void reconcileWithoutEmail() {
        for (Long uid : expenseRepository.distinctUserIds()) {
            evaluateAndPersistAlerts(uid);
        }
    }

    private void evaluateAndPersistAlerts(long userId) {
        List<Expense> expenses = expenseRepository.findByUserId(userId);
        LocalDate now = LocalDate.now();
        LocalDate startOfMonth = now.withDayOfMonth(1);
        LocalDate prevMonth = now.minusMonths(1);
        LocalDate startPrevMonth = prevMonth.withDayOfMonth(1);
        LocalDate endPrevMonth = prevMonth.withDayOfMonth(prevMonth.lengthOfMonth());

        double monthTotal = sumBetween(expenses, startOfMonth, now);
        Map<String, Double> categoryThisMonth = sumByCategoryBetween(expenses, startOfMonth, now);
        Map<String, Double> categoryPrevMonth = sumByCategoryBetween(expenses, startPrevMonth, endPrevMonth);

        for (BudgetRule rule : budgetRuleRepository.findAllActive()) {
            if ("MONTHLY_TOTAL".equalsIgnoreCase(rule.getRuleType())) {
                if (monthTotal > rule.getLimitAmount()) {
                    persistIfNew(
                            userId,
                            "BUDGET_MONTHLY_EXCEEDED",
                            SEVERITY_CRITICAL,
                            "Monthly spending ₹" + String.format("%.2f", monthTotal)
                                    + " exceeded budget limit ₹" + String.format("%.2f", rule.getLimitAmount()) + ".",
                            "ruleId=" + rule.getId()
                    );
                } else if (monthTotal > rule.getLimitAmount() * 0.85) {
                    persistIfNew(
                            userId,
                            "BUDGET_MONTHLY_WARNING",
                            SEVERITY_WARN,
                            "You have used "
                                    + String.format("%.0f", (monthTotal / rule.getLimitAmount()) * 100)
                                    + "% of your monthly budget (₹" + String.format("%.2f", monthTotal) + ").",
                            "ruleId=" + rule.getId()
                    );
                }
            }
            if ("CATEGORY_MONTHLY".equalsIgnoreCase(rule.getRuleType()) && rule.getCategory() != null) {
                double spent = categoryThisMonth.getOrDefault(rule.getCategory(), 0d);
                if (spent > rule.getLimitAmount()) {
                    persistIfNew(
                            userId,
                            "BUDGET_CATEGORY_EXCEEDED",
                            SEVERITY_CRITICAL,
                            "Category '" + rule.getCategory() + "' reached ₹" + String.format("%.2f", spent)
                                    + " vs limit ₹" + String.format("%.2f", rule.getLimitAmount()) + ".",
                            "ruleId=" + rule.getId() + ";category=" + rule.getCategory()
                    );
                }
                double prev = categoryPrevMonth.getOrDefault(rule.getCategory(), 0d);
                if (prev > 0 && spent > prev * 1.5 && spent >= 500) {
                    persistIfNew(
                            userId,
                            "CATEGORY_SPIKE",
                            SEVERITY_WARN,
                            "'" + rule.getCategory() + "' is trending much higher than last month ("
                                    + String.format("%.0f", (spent / prev) * 100) + "% of last month).",
                            "category=" + rule.getCategory()
                    );
                }
            }
        }

        detectPatterns(userId, expenses, now, monthTotal, categoryThisMonth, categoryPrevMonth);
    }

    private void detectPatterns(
            long userId,
            List<Expense> expenses,
            LocalDate now,
            double monthTotal,
            Map<String, Double> categoryThisMonth,
            Map<String, Double> categoryPrevMonth
    ) {
        LocalDate startPrevMonth = now.minusMonths(1).withDayOfMonth(1);
        LocalDate endPrevMonth = now.minusMonths(1).withDayOfMonth(now.minusMonths(1).lengthOfMonth());
        double prevMonthTotal = sumBetween(expenses, startPrevMonth, endPrevMonth);
        if (prevMonthTotal > 0 && monthTotal > prevMonthTotal * 1.2 && monthTotal >= 1000) {
            persistIfNew(
                    userId,
                    "PATTERN_MONTHLY_UP",
                    SEVERITY_WARN,
                    "This month's total is tracking "
                            + String.format("%.0f", ((monthTotal - prevMonthTotal) / prevMonthTotal) * 100)
                            + "% above last month at a comparable date window.",
                    "current=" + monthTotal + ";previous=" + prevMonthTotal
            );
        }

        double weekend = expenses.stream()
                .filter(e -> e.getDate() != null
                        && e.getDate().getMonth() == now.getMonth()
                        && e.getDate().getYear() == now.getYear())
                .filter(e -> {
                    int d = e.getDate().getDayOfWeek().getValue();
                    return d == 6 || d == 7;
                })
                .mapToDouble(Expense::getAmount)
                .sum();
        double weekday = monthTotal - weekend;
        if (weekend > weekday * 1.25 && weekend >= 800) {
            persistIfNew(
                    userId,
                    "PATTERN_WEEKEND_HEAVY",
                    SEVERITY_INFO,
                    "Weekend spending is higher than weekday spending this month — review discretionary categories.",
                    "weekend=" + weekend + ";weekday=" + weekday
            );
        }

        String topCat = categoryThisMonth.entrySet().stream()
                .max(Comparator.comparingDouble(Map.Entry::getValue))
                .map(Map.Entry::getKey)
                .orElse(null);
        if (topCat != null) {
            double prevTop = categoryPrevMonth.getOrDefault(topCat, 0d);
            double cur = categoryThisMonth.get(topCat);
            if (prevTop > 0 && cur > prevTop * 1.4) {
                persistIfNew(
                        userId,
                        "PATTERN_CATEGORY_ACCELERATION",
                        SEVERITY_INFO,
                        "Category '" + topCat + "' is growing faster than last month.",
                        "category=" + topCat
                );
            }
        }
    }

    private void persistIfNew(long userId, String type, String severity, String message, String payload) {
        if (alertRepository.existsSimilarRecent(type, message, 2, userId)) {
            return;
        }
        AlertRecord a = new AlertRecord();
        a.setUserId(userId);
        a.setAlertType(type);
        a.setSeverity(severity);
        a.setMessage(message);
        a.setPayload(payload);
        a.setCreatedAt(LocalDateTime.now());
        a.setEmailSent(false);
        a.setAcknowledged(false);
        alertRepository.insert(a);
    }

    private double sumBetween(List<Expense> expenses, LocalDate from, LocalDate to) {
        return expenses.stream()
                .filter(e -> e.getDate() != null && !e.getDate().isBefore(from) && !e.getDate().isAfter(to))
                .mapToDouble(Expense::getAmount)
                .sum();
    }

    private Map<String, Double> sumByCategoryBetween(List<Expense> expenses, LocalDate from, LocalDate to) {
        return expenses.stream()
                .filter(e -> e.getDate() != null && !e.getDate().isBefore(from) && !e.getDate().isAfter(to))
                .filter(e -> e.getCategory() != null && !e.getCategory().isBlank())
                .collect(Collectors.groupingBy(Expense::getCategory, Collectors.summingDouble(Expense::getAmount)));
    }

    private void dispatchEmailForCritical(long userId) {
        List<AlertRecord> unacked = alertRepository.findUnacknowledgedByUser(userId);
        unacked.stream()
                .filter(a -> SEVERITY_CRITICAL.equals(a.getSeverity()) && !a.isEmailSent())
                .findFirst()
                .ifPresent(alert -> {
                    String html = "<h2 style='color:#de350b'>FlowSpend Alert</h2>"
                            + "<p><strong>" + alert.getAlertType() + "</strong></p>"
                            + "<p>" + alert.getMessage() + "</p>"
                            + "<p style='color:#5e6c84;font-size:12px'>Generated at " + alert.getCreatedAt() + "</p>";
                    boolean sent = emailService.sendAlertEmail(
                            "⚠ FlowSpend Critical Alert: " + alert.getAlertType(), html);
                    if (sent) {
                        alertRepository.markEmailSent(alert.getId());
                        log.info("Email dispatched for alert id={}", alert.getId());
                    }
                });
    }

    public String bannerSummary(long userId) {
        List<AlertRecord> unacked = alertRepository.findUnacknowledgedByUser(userId);
        boolean critical = unacked.stream().anyMatch(a -> SEVERITY_CRITICAL.equals(a.getSeverity()));
        if (critical) {
            return unacked.stream()
                    .filter(a -> SEVERITY_CRITICAL.equals(a.getSeverity()))
                    .map(AlertRecord::getMessage)
                    .findFirst()
                    .orElse("Review your alerts.");
        }
        boolean warn = unacked.stream().anyMatch(a -> SEVERITY_WARN.equals(a.getSeverity()));
        if (warn) {
            return unacked.stream()
                    .filter(a -> SEVERITY_WARN.equals(a.getSeverity()))
                    .map(AlertRecord::getMessage)
                    .findFirst()
                    .orElse("You have advisory alerts.");
        }
        return "Spending looks steady. Keep logging expenses for better insights.";
    }
}
