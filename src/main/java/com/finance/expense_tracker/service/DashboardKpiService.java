package com.finance.expense_tracker.service;

import com.finance.expense_tracker.model.CategoryBudget;
import com.finance.expense_tracker.model.Expense;
import com.finance.expense_tracker.model.UserProfile;
import com.finance.expense_tracker.repository.CategoryBudgetRepository;
import com.finance.expense_tracker.repository.ExpenseRepository;
import com.finance.expense_tracker.repository.UserProfileRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Lightweight dashboard KPIs derived from JDBC-backed expense and profile data (no LLM or external APIs).
 */
@Service
public class DashboardKpiService {

    private final ExpenseRepository expenseRepository;
    private final UserProfileRepository userProfileRepository;
    private final CategoryBudgetRepository categoryBudgetRepository;

    public DashboardKpiService(
            ExpenseRepository expenseRepository,
            UserProfileRepository userProfileRepository,
            CategoryBudgetRepository categoryBudgetRepository
    ) {
        this.expenseRepository = expenseRepository;
        this.userProfileRepository = userProfileRepository;
        this.categoryBudgetRepository = categoryBudgetRepository;
    }

    public Map<String, Object> dashboard(long userId) {
        LocalDate now = LocalDate.now();
        List<Expense> month = expensesInMonth(userId, now);
        double monthlySpend = sum(month);
        double budget = resolveBudgetCap(userId);
        int dom = now.getDayOfMonth();
        int dim = YearMonth.from(now).lengthOfMonth();
        double projected = dom > 0 ? monthlySpend * ((double) dim / dom) : monthlySpend;
        Map<String, Double> byCat = sumByCategory(month);
        String risk = riskLevel(userId, monthlySpend, budget, byCat);
        String top = topCategory(byCat);

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("monthlySpend", round2(monthlySpend));
        out.put("budget", round2(budget));
        out.put("forecast", round2(projected));
        out.put("risk", risk);
        if ("HIGH".equals(risk)) {
            out.put("copilotWarning", "Projected spend may exceed your configured cap this month.");
            out.put("copilotAction", "Reduce discretionary categories until daily average drops.");
        } else if ("MEDIUM".equals(risk)) {
            out.put("copilotWarning", "Pace is elevated versus budget.");
            out.put(
                    "copilotAction",
                    "Defer non-urgent purchases and review top category: " + (top != null ? top : "(none)")
            );
        } else {
            out.put("copilotWarning", "Spend is within expected range.");
            out.put("copilotAction", "Maintain current pace; keep logging expenses.");
        }
        return out;
    }

    private double resolveBudgetCap(long userId) {
        double sumLimits = categoryBudgetRepository.sumMonthlyLimits(userId);
        double salary = userProfileRepository.findById(userId).map(UserProfile::getSalary).orElse(0d);
        double fromSalary = salary > 0 ? salary * 0.5 : 0;
        double cap = Math.max(sumLimits, fromSalary);
        if (cap <= 0) {
            cap = 10000;
        }
        return cap;
    }

    private List<Expense> expensesInMonth(long userId, LocalDate month) {
        return expenseRepository.findByUserId(userId).stream()
                .filter(e -> e.getDate() != null
                        && e.getDate().getMonth() == month.getMonth()
                        && e.getDate().getYear() == month.getYear())
                .collect(Collectors.toList());
    }

    private static double sum(List<Expense> list) {
        return list.stream().mapToDouble(Expense::getAmount).sum();
    }

    private static Map<String, Double> sumByCategory(List<Expense> list) {
        return list.stream()
                .filter(e -> e.getCategory() != null && !e.getCategory().isBlank())
                .collect(Collectors.groupingBy(
                        e -> e.getCategory().toLowerCase(Locale.ROOT),
                        Collectors.summingDouble(Expense::getAmount)
                ));
    }

    private static String topCategory(Map<String, Double> cat) {
        return cat.entrySet().stream()
                .max(Comparator.comparingDouble(Map.Entry::getValue))
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    private boolean hasCategorySpike(long userId, Map<String, Double> thisMonth) {
        for (CategoryBudget b : categoryBudgetRepository.findByUserId(userId)) {
            String key = b.getCategory() == null ? "" : b.getCategory().toLowerCase(Locale.ROOT);
            double spent = thisMonth.getOrDefault(key, 0d);
            if (spent > b.getMonthlyLimit() * 1.15) {
                return true;
            }
        }
        return false;
    }

    private String riskLevel(long userId, double monthlyTotal, double budget, Map<String, Double> cat) {
        LocalDate now = LocalDate.now();
        int dom = now.getDayOfMonth();
        int dim = YearMonth.from(now).lengthOfMonth();
        double projected = dom > 0 ? monthlyTotal * ((double) dim / dom) : monthlyTotal;
        if (projected > budget * 0.95 || hasCategorySpike(userId, cat)) {
            return "HIGH";
        }
        if (projected > budget * 0.8) {
            return "MEDIUM";
        }
        return "LOW";
    }

    private static double round2(double v) {
        return Math.round(v * 100d) / 100d;
    }
}
