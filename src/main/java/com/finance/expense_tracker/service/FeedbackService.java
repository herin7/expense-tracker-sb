package com.finance.expense_tracker.service;

import com.finance.expense_tracker.model.FeedbackSubmission;
import com.finance.expense_tracker.repository.FeedbackRepository;
import com.finance.expense_tracker.security.CurrentUserService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final CurrentUserService currentUserService;

    public FeedbackService(FeedbackRepository feedbackRepository, CurrentUserService currentUserService) {
        this.feedbackRepository = feedbackRepository;
        this.currentUserService = currentUserService;
    }

    public String saveSubmission(FeedbackSubmission submission) {
        String name = trimToEmpty(submission.getSubmitterName());
        String email = trimToEmpty(submission.getSubmitterEmail());
        String message = trimToEmpty(submission.getMessage());

        if (name.length() < 2) {
            return "Please enter a valid name.";
        }
        if (!email.contains("@") || email.length() < 5) {
            return "Please enter a valid email.";
        }
        if (message.length() < 10) {
            return "Message should be at least 10 characters.";
        }

        submission.setUserId(currentUserService.getUserIdOrThrow());
        submission.setSubmitterName(name);
        submission.setSubmitterEmail(email);
        submission.setRoleType(normalizeRole(submission.getRoleType()));
        submission.setPriority(normalizePriority(submission.getPriority()));
        submission.setMessage(message);
        feedbackRepository.insert(submission);
        return null;
    }

    public List<FeedbackSubmission> getAllForCurrentUser() {
        return feedbackRepository.findByUserId(currentUserService.getUserIdOrThrow());
    }

    public long getSubmissionCount() {
        return feedbackRepository.countByUserId(currentUserService.getUserIdOrThrow());
    }

    public Map<String, Long> getPriorityCounts() {
        return feedbackRepository.priorityCounts(currentUserService.getUserIdOrThrow());
    }

    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    private String normalizeRole(String roleType) {
        if ("ADMIN".equalsIgnoreCase(roleType)) {
            return "ADMIN";
        }
        return "CITIZEN";
    }

    private String normalizePriority(String priority) {
        if ("HIGH".equalsIgnoreCase(priority) || "MEDIUM".equalsIgnoreCase(priority)) {
            return priority.toUpperCase();
        }
        return "LOW";
    }
}
