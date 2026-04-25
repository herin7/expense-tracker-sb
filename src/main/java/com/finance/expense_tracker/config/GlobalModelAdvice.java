package com.finance.expense_tracker.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Single-user mode: always exposes the fixed user as signed-in to every view.
 */
@ControllerAdvice
public class GlobalModelAdvice {

    @ModelAttribute
    public void authUser(Model model) {
        model.addAttribute("signedIn", Boolean.TRUE);
        model.addAttribute("currentUserName", "Me");
        model.addAttribute("currentUserEmail", "admin@local");
    }
}

