package com.finance.expense_tracker.controller;

import com.finance.expense_tracker.service.AgentService;
import com.finance.expense_tracker.service.LlmService;
import com.finance.expense_tracker.security.CurrentUserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@Controller
public class TaxConsultantController {

    private final LlmService llmService;
    private final AgentService agentService;
    private final CurrentUserService currentUserService;

    public TaxConsultantController(LlmService llmService, AgentService agentService, CurrentUserService currentUserService) {
        this.llmService = llmService;
        this.agentService = agentService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/tax-consultant")
    public String page(Model model) {
        model.addAttribute("pageTitle", "AI Tax Consultant");
        model.addAttribute("activeNav", "tax");
        model.addAttribute("anthropicConfigured", !llmService.resolveAnthropicKey().isBlank());
        return "tax-consultant";
    }

    @PostMapping("/tax-consultant/ask")
    public String ask(@RequestParam String question, Model model) {
        model.addAttribute("pageTitle", "AI Tax Consultant");
        model.addAttribute("activeNav", "tax");
        model.addAttribute("question", question);
        model.addAttribute("anthropicConfigured", !llmService.resolveAnthropicKey().isBlank());

        if (question == null || question.isBlank()) {
            model.addAttribute("error", "Please enter a question.");
            return "tax-consultant";
        }

        if (llmService.resolveAnthropicKey().isBlank()) {
            model.addAttribute("error", "Anthropic API key is not configured. Add it in Settings.");
            return "tax-consultant";
        }

        Map<String, Object> summary = agentService.summary(currentUserService.getUserIdOrThrow());
        String prompt = "User asks: " + question + "\n" +
                "User's spending context: this month ₹" + summary.get("thisMonthTotal") +
                ", last month ₹" + summary.get("lastMonthTotal") +
                ", top category " + summary.get("topCategory") + ".\n" +
                "Provide practical Indian personal tax guidance in 4-6 bullet points. " +
                "Mention assumptions and add a short disclaimer to consult a CA for filing decisions.";

        String answer = llmService.chatWithProvider(List.of(
                Map.of("role", "system", "content",
                        "You are an Indian personal finance and tax consultant bot. " +
                                "Be concise, practical, and avoid legal overclaiming. Plain text output."),
                Map.of("role", "user", "content", prompt)
        ), "anthropic");

        if (answer == null || answer.isBlank()) {
            model.addAttribute("error", "Claude API did not return a response. Check key validity in Settings.");
            return "tax-consultant";
        }

        model.addAttribute("answer", answer);
        return "tax-consultant";
    }
}
