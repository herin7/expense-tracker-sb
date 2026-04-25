package com.finance.expense_tracker.controller;

import com.finance.expense_tracker.security.CurrentUserService;
import com.finance.expense_tracker.service.AgentService;
import com.finance.expense_tracker.service.LlmService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * MVC controller for the Purchase Advisor page (/advisor).
 * Combines rule-based evaluation from AgentService with optional LLM commentary.
 */
@Controller
@RequestMapping("/advisor")
public class AdvisorController {

    private final AgentService agentService;
    private final LlmService llmService;
    private final CurrentUserService currentUserService;

    public AdvisorController(AgentService agentService, LlmService llmService,
                              CurrentUserService currentUserService) {
        this.agentService = agentService;
        this.llmService = llmService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public String show(Model model) {
        model.addAttribute("pageTitle", "Purchase Advisor");
        model.addAttribute("activeNav", "advisor");
        model.addAttribute("llmAvailable", llmService.isAvailable());
        return "advisor";
    }

    @PostMapping("/evaluate")
    public String evaluate(
            @RequestParam String item,
            @RequestParam double price,
            @RequestParam(required = false, defaultValue = "") String notes,
            Model model) {

        model.addAttribute("pageTitle", "Purchase Advisor");
        model.addAttribute("activeNav", "advisor");
        model.addAttribute("item", item);
        model.addAttribute("price", price);
        model.addAttribute("notes", notes);

        long uid = currentUserService.getUserIdOrThrow();
        Map<String, Object> result = agentService.evaluatePurchase(uid, item, price);
        model.addAttribute("decision", result.get("decision"));
        model.addAttribute("reason", result.get("reason"));
        model.addAttribute("savingsImpact", result.get("savingsImpact"));
        model.addAttribute("summary", agentService.summary(uid));
        model.addAttribute("llmAvailable", llmService.isAvailable());

        if (llmService.isAvailable()) {
            String prompt = String.format(
                    "A user wants to buy '%s' for ₹%.2f. Notes: %s. " +
                    "Rule-based decision: %s. Reason: %s. " +
                    "Give brief, actionable advice in 2–3 sentences.",
                    item, price,
                    notes.isBlank() ? "none" : notes,
                    result.get("decision"), result.get("reason")
            );
            String llmAdvice = llmService.chat(List.of(
                    Map.of("role", "system", "content", "You are a concise personal finance advisor. Plain text, no markdown."),
                    Map.of("role", "user", "content", prompt)
            ));
            if (llmAdvice != null) model.addAttribute("llmAdvice", llmAdvice);
        }

        return "advisor";
    }
}
