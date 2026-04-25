package com.finance.expense_tracker.controller;

import com.finance.expense_tracker.repository.ChatMessageRepository;
import com.finance.expense_tracker.security.CurrentUserService;
import com.finance.expense_tracker.service.AgentService;
import com.finance.expense_tracker.service.LlmService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * REST endpoints for AI-powered financial analysis and chat.
 * GET  /agent/summary   — month totals, MoM, category breakdown
 * GET  /agent/insights  — structured insight items
 * GET  /agent/advice    — actionable recommendations
 * POST /agent/chat      — conversational LLM (requires API key in Settings)
 * POST /agent/evaluate-purchase — ALLOW/DELAY/DENY for a proposed purchase
 */
@RestController
@RequestMapping("/agent")
public class AgentController {

    private final AgentService agentService;
    private final LlmService llmService;
    private final ChatMessageRepository chatMessageRepository;
    private final CurrentUserService currentUserService;

    public AgentController(AgentService agentService, LlmService llmService,
                           ChatMessageRepository chatMessageRepository,
                           CurrentUserService currentUserService) {
        this.agentService = agentService;
        this.llmService = llmService;
        this.chatMessageRepository = chatMessageRepository;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> summary() {
        return ResponseEntity.ok(agentService.summary(currentUserService.getUserIdOrThrow()));
    }

    @GetMapping("/insights")
    public ResponseEntity<List<Map<String, Object>>> insights() {
        return ResponseEntity.ok(agentService.insights(currentUserService.getUserIdOrThrow()));
    }

    @GetMapping("/advice")
    public ResponseEntity<List<Map<String, Object>>> advice() {
        return ResponseEntity.ok(agentService.advice(currentUserService.getUserIdOrThrow()));
    }

    @PostMapping("/evaluate-purchase")
    public ResponseEntity<Map<String, Object>> evaluatePurchase(@RequestBody Map<String, Object> req) {
        long uid = currentUserService.getUserIdOrThrow();
        String item = (String) req.getOrDefault("item", "");
        double price = ((Number) req.getOrDefault("price", 0)).doubleValue();
        if (item.isBlank() || price <= 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "item and price are required."));
        }
        Map<String, Object> result = agentService.evaluatePurchase(uid, item, price);

        if (llmService.isAvailable()) {
            String prompt = String.format(
                    "A user wants to buy '%s' for ₹%.2f. Rule-based decision: %s. Reason: %s. " +
                    "Confirm or refine this advice in 2–3 sentences.",
                    item, price, result.get("decision"), result.get("reason")
            );
            String llmAdvice = llmService.chat(List.of(
                    Map.of("role", "system", "content", "You are a concise personal finance advisor."),
                    Map.of("role", "user", "content", prompt)
            ));
            if (llmAdvice != null) result.put("llmAdvice", llmAdvice);
        }
        return ResponseEntity.ok(result);
    }

    @PostMapping("/chat")
    public ResponseEntity<?> chat(@RequestBody Map<String, String> req) {
        if (!llmService.isAvailable()) {
            return ResponseEntity.status(503).body(Map.of(
                    "error", "No LLM API key configured. Add your OpenAI or Anthropic key in Settings."));
        }
        long uid = currentUserService.getUserIdOrThrow();
        String userMessage = req.getOrDefault("message", "").trim();
        if (userMessage.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Message cannot be empty."));
        }

        Map<String, Object> summary = agentService.summary(uid);
        String system = "You are FlowSpend AI, a personal finance assistant. " +
                "Current month spend: ₹" + summary.get("thisMonthTotal") + ". " +
                "Last month: ₹" + summary.get("lastMonthTotal") + ". " +
                "MoM change: " + summary.get("momChangePercent") + "%. " +
                "Top category: " + summary.get("topCategory") + ". " +
                "Be concise, helpful, and specific to the user's actual numbers. " +
                "Answer in plain text without markdown formatting.";

        String convKey = "user:" + uid;
        chatMessageRepository.save(convKey, "user", userMessage);

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", system));
        messages.addAll(chatMessageRepository.findRecent(convKey, 10));

        String reply = llmService.chat(messages);
        if (reply == null) {
            return ResponseEntity.status(502).body(Map.of(
                    "error", "LLM provider returned no response. Check your API key in Settings."));
        }

        chatMessageRepository.save(convKey, "assistant", reply);
        return ResponseEntity.ok(Map.of("reply", reply));
    }

    @PostMapping("/chat/clear")
    public ResponseEntity<?> clearChat() {
        long uid = currentUserService.getUserIdOrThrow();
        chatMessageRepository.clearConversation("user:" + uid);
        return ResponseEntity.ok(Map.of("cleared", true));
    }
}
