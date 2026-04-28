package com.finance.expense_tracker.controller;

import com.finance.expense_tracker.model.FeedbackSubmission;
import com.finance.expense_tracker.service.FeedbackService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @GetMapping("/feedback")
    public String feedbackForm(Model model) {
        model.addAttribute("pageTitle", "Citizen feedback");
        model.addAttribute("activeNav", "feedback");
        return "feedback-form";
    }

    @PostMapping("/feedback")
    public String submitFeedback(FeedbackSubmission submission, RedirectAttributes redirectAttributes) {
        String error = feedbackService.saveSubmission(submission);
        if (error != null) {
            redirectAttributes.addFlashAttribute("flashErr", error);
            return "redirect:/feedback";
        }
        redirectAttributes.addFlashAttribute("flashOk", "Submission saved. Thank you for your feedback.");
        return "redirect:/feedback";
    }

    @GetMapping("/reports/feedback")
    public String feedbackReport(Model model) {
        model.addAttribute("pageTitle", "Feedback report");
        model.addAttribute("activeNav", "reports");
        model.addAttribute("totalSubmissions", feedbackService.getSubmissionCount());
        model.addAttribute("priorityCounts", feedbackService.getPriorityCounts());
        model.addAttribute("rows", feedbackService.getAllForCurrentUser());
        return "report-feedback";
    }
}
