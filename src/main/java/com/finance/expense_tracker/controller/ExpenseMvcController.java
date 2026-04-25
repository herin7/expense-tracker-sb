package com.finance.expense_tracker.controller;

import com.finance.expense_tracker.model.Expense;
import com.finance.expense_tracker.service.ExpenseService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class ExpenseMvcController {

    private final ExpenseService expenseService;

    public ExpenseMvcController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @GetMapping("/expenses")
    public String list(Model model) {
        model.addAttribute("expenses", expenseService.getAllExpenses());
        model.addAttribute("pageTitle", "Expenses");
        model.addAttribute("activeNav", "expenses");
        return "expenses-list";
    }

    @GetMapping("/expenses/new")
    public String newForm(Model model) {
        model.addAttribute("pageTitle", "Add expense");
        model.addAttribute("activeNav", "expenses");
        return "add-expense";
    }

    @PostMapping("/expenses")
    public String addExpense(Expense expense) {
        expenseService.saveExpense(expense);
        return "redirect:/expenses";
    }

    @PostMapping("/expenses/delete/{id}")
    public String deleteExpense(@PathVariable long id) {
        expenseService.deleteExpense(id);
        return "redirect:/expenses";
    }
}
