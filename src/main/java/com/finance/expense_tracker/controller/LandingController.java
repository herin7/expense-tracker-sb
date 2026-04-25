package com.finance.expense_tracker.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LandingController {

    @GetMapping({"/", "/home"})
    public String landing() {
        return "redirect:/dashboard";
    }
}

