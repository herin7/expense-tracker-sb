package com.finance.expense_tracker.service;

import com.finance.expense_tracker.model.Expense;
import com.finance.expense_tracker.repository.BudgetRuleRepository;
import com.finance.expense_tracker.repository.ExpenseRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Provides financial analysis: summary, insights, and actionable advice.
 * All logic is local — no external calls here; LLM enrichment is done in controllers.
 */
@Service
public class AgentService {

    private final ExpenseRepository expenseRepository;
    private final BudgetRuleRepository budgetRuleRepository;

    public AgentService(ExpenseRepository expenseRepository, BudgetRuleRepository budgetRuleRepository) {
        this.expenseRepository = expenseRepository;
        this.budgetRuleRepository = budgetRuleRepository;
    }

    /** Month totals, MoM %, category breakdown, top category, active rule count. */
    public Map<String, Object> summary(long userId) {
        List<Expense> all = expenseRepository.findByUserId(userId);
        LocalDate now = LocalDate.now();
        LocalDate som = now.withDayOfMonth(1);
        LocalDate prevSom = now.minusMonths(1).withDayOfMonth(1);
        LocalDate prevEom = now.minusMonths(1).withDayOfMonth(now.minusMonths(1).lengthOfMonth());

        double thisMonth = sum(all, som, now);
        double lastMonth = sum(all, prevSom, prevEom);
        double momPct = lastMonth > 0 ? ((thisMonth - lastMonth) / lastMonth) * 100 : 0;

        Map<String, Double> catTotals = catSum(all, som, now);
        String topCat = catTotals.entrySet().stream()
                .max(Comparator.comparingDouble(Map.Entry::getValue))
                .map(Map.Entry::getKey).orElse("N/A");

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("thisMonthTotal", round(thisMonth));
        result.put("lastMonthTotal", round(lastMonth));
        result.put("momChangePercent", round(momPct));
        result.put("categoryTotals", catTotals);
        result.put("topCategory", topCat);
        result.put("activeRuleCount", budgetRuleRepository.findAllActive().size());
        return result;
    }

    /** Structured insight items based on spending patterns. */
    public List<Map<String, Object>> insights(long userId) {
        List<Expense> all = expenseRepository.findByUserId(userId);
        LocalDate now = LocalDate.now();
        LocalDate som = now.withDayOfMonth(1);
        LocalDate prevSom = now.minusMonths(1).withDayOfMonth(1);
        LocalDate prevEom = now.minusMonths(1).withDayOfMonth(now.minusMonths(1).lengthOfMonth());

        double thisMonth = sum(all, som, now);
        double lastMonth = sum(all, prevSom, prevEom);
        Map<String, Double> catThis = catSum(all, som, now);
        Map<String, Double> catPrev = catSum(all, prevSom, prevEom);

        List<Map<String, Object>> items = new ArrayList<>();

        if (lastMonth > 0 && thisMonth > lastMonth * 1.1) {
            items.add(Map.of(
                    "type", "OVERSPENDING_TREND",
                    "message", String.format("Spending is %.0f%% above last month.", ((thisMonth - lastMonth) / lastMonth) * 100)
            ));
        }

        catThis.forEach((cat, val) -> {
            double prev = catPrev.getOrDefault(cat, 0d);
            if (prev > 0 && val > prev * 1.3) {
                items.add(Map.of(
                        "type", "CATEGORY_ACCELERATION",
                        "message", String.format("'%s' is up %.0f%% vs last month.", cat, ((val - prev) / prev) * 100)
                ));
            }
        });

        double weekend = all.stream()
                .filter(e -> e.getDate() != null
                        && e.getDate().getMonth() == now.getMonth()
                        && e.getDate().getYear() == now.getYear())
                .filter(e -> {
                    int d = e.getDate().getDayOfWeek().getValue();
                    return d == 6 || d == 7;
                })
                .mapToDouble(Expense::getAmount).sum();
        if (weekend > (thisMonth - weekend) * 1.2 && weekend > 500) {
            items.add(Map.of("type", "WEEKEND_PATTERN",
                    "message", "Weekend spending dominates this month — review discretionary categories."));
        }

        return items;
    }

    /** Actionable recommendations derived from active budget rules. */
    public List<Map<String, Object>> advice(long userId) {
        List<Expense> all = expenseRepository.findByUserId(userId);
        LocalDate now = LocalDate.now();
        LocalDate som = now.withDayOfMonth(1);
        double thisMonth = sum(all, som, now);
        Map<String, Double> catThis = catSum(all, som, now);
        List<Map<String, Object>> result = new ArrayList<>();

        budgetRuleRepository.findAllActive().forEach(rule -> {
            if ("MONTHLY_TOTAL".equalsIgnoreCase(rule.getRuleType())) {
                double over = thisMonth - rule.getLimitAmount();
                if (over > 0) {
                    result.add(Map.of(
                            "action", "REDUCE_TOTAL",
                            "message", String.format("Cut ₹%.0f more to stay under your monthly cap.", over)
                    ));
                }
            } else if ("CATEGORY_MONTHLY".equalsIgnoreCase(rule.getRuleType()) && rule.getCategory() != null) {
                double spent = catThis.getOrDefault(rule.getCategory(), 0d);
                if (spent > rule.getLimitAmount()) {
                    result.add(Map.of(
                            "action", "REDUCE_CATEGORY",
                            "message", String.format("Reduce '%s' by ₹%.0f to meet its limit.",
                                    rule.getCategory(), spent - rule.getLimitAmount())
                    ));
                }
            }
        });

        if (result.isEmpty()) {
            result.add(Map.of("action", "ON_TRACK",
                    "message", "You are within all budget limits this month. Keep it up!"));
        }
        return result;
    }

    /**
     * Evaluates a proposed purchase and returns ALLOW / DELAY / DENY with a reason.
     */
    public Map<String, Object> evaluatePurchase(long userId, String item, double price) {
        Map<String, Object> s = summary(userId);
        List<Map<String, Object>> adv = advice(userId);

        double thisMonth = ((Number) s.get("thisMonthTotal")).doubleValue();
        double lastMonth = ((Number) s.get("lastMonthTotal")).doubleValue();

        String decision = "ALLOW";
        String reason = "Within budget — purchase looks fine.";

        for (Map<String, Object> a : adv) {
            if ("REDUCE_TOTAL".equals(a.get("action"))) {
                decision = "DENY";
                reason = "You are already over your monthly budget. " + a.get("message");
                break;
            }
        }

        if ("ALLOW".equals(decision) && lastMonth > 0 && (thisMonth + price) > lastMonth * 1.15) {
            decision = "DELAY";
            reason = "Adding ₹" + String.format("%.0f", price) +
                    " would push spending significantly above last month. Consider delaying.";
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("item", item);
        result.put("price", price);
        result.put("decision", decision);
        result.put("reason", reason);
        result.put("savingsImpact", round(lastMonth > 0 ? (price / lastMonth) * 100 : 0));
        return result;
    }

    private double sum(List<Expense> expenses, LocalDate from, LocalDate to) {
        return expenses.stream()
                .filter(e -> e.getDate() != null && !e.getDate().isBefore(from) && !e.getDate().isAfter(to))
                .mapToDouble(Expense::getAmount).sum();
    }

    private Map<String, Double> catSum(List<Expense> expenses, LocalDate from, LocalDate to) {
        return expenses.stream()
                .filter(e -> e.getDate() != null && !e.getDate().isBefore(from) && !e.getDate().isAfter(to))
                .filter(e -> e.getCategory() != null && !e.getCategory().isBlank())
                .collect(Collectors.groupingBy(Expense::getCategory, Collectors.summingDouble(Expense::getAmount)));
    }

    private double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
