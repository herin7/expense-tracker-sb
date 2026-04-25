package com.finance.expense_tracker.controller;

import com.finance.expense_tracker.service.EmailService;
import com.finance.expense_tracker.service.LlmService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class SettingsController {

    private final EmailService emailService;
    private final LlmService llmService;

    public SettingsController(EmailService emailService, LlmService llmService) {
        this.emailService = emailService;
        this.llmService = llmService;
    }

    @GetMapping("/settings")
    public String page(Model model) {
        model.addAttribute("pageTitle", "Settings");
        model.addAttribute("activeNav", "settings");
        model.addAttribute("emailEnabled", emailService.isEnabled());
        model.addAttribute("llmAvailable", llmService.isAvailable());

        String brevoKey = emailService.getSetting("brevo_api_key");
        model.addAttribute("brevoKeySet", !brevoKey.isBlank());

        String recipient = emailService.getSetting("notification_recipient_email");
        model.addAttribute("recipientEmail", recipient);

        String openaiKey = llmService.resolveOpenaiKey();
        model.addAttribute("openaiKeySet", !openaiKey.isBlank());

        String anthropicKey = llmService.resolveAnthropicKey();
        model.addAttribute("anthropicKeySet", !anthropicKey.isBlank());

        return "settings";
    }

    @PostMapping("/settings/save")
    public String save(
            @RequestParam(required = false) String brevoApiKey,
            @RequestParam(required = false) String recipientEmail,
            @RequestParam(required = false) String openaiApiKey,
            @RequestParam(required = false) String anthropicApiKey,
            @RequestParam(required = false) String emailEnabled,
            RedirectAttributes ra) {

        if (brevoApiKey != null && !brevoApiKey.isBlank()) {
            emailService.saveSetting("brevo_api_key", brevoApiKey.trim());
        }
        if (recipientEmail != null && !recipientEmail.isBlank()) {
            emailService.saveSetting("notification_recipient_email", recipientEmail.trim());
        }
        if (openaiApiKey != null && !openaiApiKey.isBlank()) {
            emailService.saveSetting("openai_api_key", openaiApiKey.trim());
        }
        if (anthropicApiKey != null && !anthropicApiKey.isBlank()) {
            emailService.saveSetting("anthropic_api_key", anthropicApiKey.trim());
        }
        emailService.saveSetting("email_notifications_enabled",
                "on".equalsIgnoreCase(emailEnabled) ? "true" : "false");

        ra.addFlashAttribute("flashOk", "Settings saved.");
        return "redirect:/settings";
    }
}
