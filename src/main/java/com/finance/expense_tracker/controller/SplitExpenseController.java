package com.finance.expense_tracker.controller;

import com.finance.expense_tracker.service.SplitExpenseService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class SplitExpenseController {

    private final SplitExpenseService splitExpenseService;

    public SplitExpenseController(SplitExpenseService splitExpenseService) {
        this.splitExpenseService = splitExpenseService;
    }

    @GetMapping("/split-expenses")
    public String page(Model model) {
        model.addAttribute("pageTitle", "Split with friends");
        model.addAttribute("activeNav", "split");
        model.addAttribute("rows", splitExpenseService.getAllForCurrentUser());
        model.addAttribute("settlementRows", splitExpenseService.settlementRows());
        return "split-expenses";
    }

    @PostMapping("/split-expenses")
    public String save(
            @RequestParam String title,
            @RequestParam double totalAmount,
            @RequestParam String paidBy,
            @RequestParam String participantsCsv,
            RedirectAttributes redirectAttributes
    ) {
        String error = splitExpenseService.save(title, totalAmount, paidBy, participantsCsv);
        if (error != null) {
            redirectAttributes.addFlashAttribute("flashErr", error);
        } else {
            redirectAttributes.addFlashAttribute("flashOk", "Split expense saved.");
        }
        return "redirect:/split-expenses";
    }
}
