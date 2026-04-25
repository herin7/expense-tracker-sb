package com.finance.expense_tracker.controller;

import com.finance.expense_tracker.model.Expense;
import com.finance.expense_tracker.security.CurrentUserService;
import com.finance.expense_tracker.service.AlertOrchestrationService;
import com.finance.expense_tracker.service.DashboardKpiService;
import com.finance.expense_tracker.service.ExpenseService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.Map;

@Controller
public class DashboardController {

    private final ExpenseService expenseService;
    private final AlertOrchestrationService alertOrchestrationService;
    private final DashboardKpiService dashboardKpiService;
    private final CurrentUserService currentUserService;

    public DashboardController(
            ExpenseService expenseService,
            AlertOrchestrationService alertOrchestrationService,
            DashboardKpiService dashboardKpiService,
            CurrentUserService currentUserService
    ) {
        this.expenseService = expenseService;
        this.alertOrchestrationService = alertOrchestrationService;
        this.dashboardKpiService = dashboardKpiService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        long uid = currentUserService.getUserIdOrThrow();
        List<Expense> list = expenseService.getAllExpenses();
        double monthlyTotal = expenseService.getCurrentMonthTotal();
        Map<String, Double> categorySummary = expenseService.getCategorySummary();
        double categorySpendTotal = categorySummary.values().stream().mapToDouble(Double::doubleValue).sum();
        String banner = alertOrchestrationService.bannerSummary(uid);
        Map<String, Object> dash = dashboardKpiService.dashboard(uid);

        model.addAttribute("expenses", list);
        model.addAttribute("monthlyTotal", monthlyTotal);
        model.addAttribute("categorySummary", categorySummary);
        model.addAttribute("categorySpendTotal", categorySpendTotal);
        model.addAttribute("banner", banner);
        model.addAttribute("bannerType", bannerType(banner));
        model.addAttribute("dash", dash);
        model.addAttribute("pageTitle", "Dashboard");
        model.addAttribute("activeNav", "dashboard");

        return "dashboard";
    }

    private String bannerType(String banner) {
        if (banner == null) {
            return "success";
        }
        String b = banner.toLowerCase();
        if (b.contains("exceeded") || b.contains("crossed") || b.contains("above")) {
            return "danger";
        }
        if (b.contains("trending") || b.contains("warning") || b.contains("used")) {
            return "warn";
        }
        return "success";
    }
}
