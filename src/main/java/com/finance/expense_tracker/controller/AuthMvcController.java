package com.finance.expense_tracker.controller;

import com.finance.expense_tracker.service.UserRegistrationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthMvcController {

    private final UserRegistrationService userRegistrationService;

    public AuthMvcController(UserRegistrationService userRegistrationService) {
        this.userRegistrationService = userRegistrationService;
    }

    @GetMapping("/login")
    public String login(
            @RequestParam(value = "error", required = false) String error,
            Model model
    ) {
        if (error != null) {
            model.addAttribute("loginError", "Invalid email or password.");
        }
        model.addAttribute("pageTitle", "Sign in");
        return "login";
    }

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("pageTitle", "Create account");
        return "register";
    }

    @PostMapping("/perform-register")
    public String performRegister(
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String password,
            @RequestParam(required = false) String displayName,
            RedirectAttributes ra,
            Model model
    ) {
        String e = email != null ? email.trim() : "";
        String pw = password != null ? password : "";
        String dn = displayName != null ? displayName.trim() : "";

        if (e.isEmpty()) {
            model.addAttribute("registerError", "Email is required.");
            model.addAttribute("pageTitle", "Create account");
            return "register";
        }
        if (!e.contains("@") || e.length() < 5) {
            model.addAttribute("registerError", "Enter a valid email address.");
            model.addAttribute("emailValue", e);
            model.addAttribute("pageTitle", "Create account");
            return "register";
        }
        if (pw.length() < 6) {
            model.addAttribute("registerError", "Password must be at least 6 characters.");
            model.addAttribute("emailValue", e);
            model.addAttribute("displayNameValue", dn);
            model.addAttribute("pageTitle", "Create account");
            return "register";
        }

        try {
            userRegistrationService.register(e, pw, dn.isEmpty() ? null : dn);
            ra.addFlashAttribute("registered", "Account created — sign in below.");
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("registerError", ex.getMessage());
            model.addAttribute("emailValue", e);
            model.addAttribute("displayNameValue", dn);
            model.addAttribute("pageTitle", "Create account");
            return "register";
        }
    }
}
