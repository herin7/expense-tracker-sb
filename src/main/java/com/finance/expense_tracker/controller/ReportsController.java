package com.finance.expense_tracker.controller;

import com.finance.expense_tracker.model.Expense;
import com.finance.expense_tracker.service.ExpenseService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class ReportsController {

    private final ExpenseService expenseService;

    public ReportsController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @GetMapping("/reports/monthly")
    public String monthlyReport(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            Model model
    ) {
        LocalDate anchor = LocalDate.now();
        if (year != null && month != null) {
            anchor = LocalDate.of(year, month, 1);
        }
        YearMonth ym = YearMonth.from(anchor);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();

        List<Expense> rows = expenseService.getAllExpenses().stream()
                .filter(e -> e.getDate() != null && !e.getDate().isBefore(start) && !e.getDate().isAfter(end))
                .sorted((a, b) -> b.getDate().compareTo(a.getDate()))
                .collect(Collectors.toList());

        double total = rows.stream().mapToDouble(Expense::getAmount).sum();
        Map<String, Double> byCategory = rows.stream()
                .filter(e -> e.getCategory() != null && !e.getCategory().isBlank())
                .collect(Collectors.groupingBy(Expense::getCategory, Collectors.summingDouble(Expense::getAmount)));

        model.addAttribute("year", ym.getYear());
        model.addAttribute("month", ym.getMonth().name());
        model.addAttribute("expenses", rows);
        model.addAttribute("total", total);
        model.addAttribute("byCategory", byCategory);
        model.addAttribute("pageTitle", "Monthly report");
        model.addAttribute("activeNav", "reports");
        return "report-monthly";
    }
}
