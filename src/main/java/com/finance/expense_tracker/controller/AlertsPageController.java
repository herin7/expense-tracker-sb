package com.finance.expense_tracker.controller;

import com.finance.expense_tracker.model.AlertRecord;
import com.finance.expense_tracker.repository.AlertRepository;
import com.finance.expense_tracker.security.CurrentUserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class AlertsPageController {

    private final AlertRepository alertRepository;
    private final CurrentUserService currentUserService;

    public AlertsPageController(AlertRepository alertRepository, CurrentUserService currentUserService) {
        this.alertRepository = alertRepository;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/alerts")
    public String page(Model model) {
        long uid = currentUserService.getUserIdOrThrow();
        List<AlertRecord> alerts = alertRepository.findRecentByUser(uid, 100);
        model.addAttribute("alerts", alerts);
        model.addAttribute("pageTitle", "Alerts");
        model.addAttribute("activeNav", "alerts");
        return "alerts";
    }

    @PostMapping("/alerts/ack")
    public String acknowledge(@RequestParam long id) {
        alertRepository.acknowledgeForUser(id, currentUserService.getUserIdOrThrow());
        return "redirect:/alerts";
    }
}
