package com.finance.expense_tracker.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LandingController {

    @GetMapping("/")
    public String landing() {
        return "landing";
    }

    @GetMapping("/home")
    public String home() {
        return "redirect:/dashboard";
    }
}

