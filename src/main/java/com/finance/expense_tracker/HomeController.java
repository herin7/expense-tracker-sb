package com.finance.expense_tracker;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
public class HomeController {

    private final ExpenseService expenseService;

    public HomeController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    // ✅ HOME PAGE
    @GetMapping("/")
    public String home(Model model) {

        List<Expense> list = expenseService.getAllExpenses();

        String alert = expenseService.checkAlert();
        String categoryAlert = expenseService.checkCategoryAlert();

        if (categoryAlert != null && !categoryAlert.isEmpty()) {
            alert = alert + " | " + categoryAlert;
        }

        double monthlyTotal = expenseService.getCurrentMonthTotal();
        Map<String, Double> categorySummary = expenseService.getCategorySummary();

        model.addAttribute("expenses", list);
        model.addAttribute("alert", alert);
        model.addAttribute("monthlyTotal", monthlyTotal);
        model.addAttribute("categorySummary", categorySummary);

        if (alert != null && (alert.contains("Warning") || alert.contains("⚠"))) {
            model.addAttribute("alertType", "danger");
        } else {
            model.addAttribute("alertType", "success");
        }

        return "index";
    }

    // ✅ FIX: Handle GET /expenses (important)
    @GetMapping("/expenses")
    public String redirectToHome() {
        return "redirect:/";
    }

    // ✅ ADD EXPENSE
    @PostMapping("/expenses")
    public String addExpense(Expense expense) {

        System.out.println("🔥 DATA RECEIVED:");
        System.out.println("Title: " + expense.getTitle());
        System.out.println("Amount: " + expense.getAmount());
        System.out.println("Category: " + expense.getCategory());
        System.out.println("Date: " + expense.getDate());

        expenseService.saveExpense(expense);

        return "redirect:/";
    }

    // ✅ DELETE EXPENSE
    @PostMapping("/expenses/delete/{id}")
    public String deleteExpense(@PathVariable Long id) {
        expenseService.deleteExpense(id);
        return "redirect:/";
    }
}