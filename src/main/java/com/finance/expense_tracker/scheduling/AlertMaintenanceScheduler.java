package com.finance.expense_tracker.scheduling;

import com.finance.expense_tracker.service.AlertOrchestrationService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AlertMaintenanceScheduler {

    private final AlertOrchestrationService alertOrchestrationService;

    public AlertMaintenanceScheduler(AlertOrchestrationService alertOrchestrationService) {
        this.alertOrchestrationService = alertOrchestrationService;
    }

    /**
     * Infrequent reconciliation only (no email). Trigger-based email handles real-time critical paths.
     */
    @Scheduled(cron = "0 15 3 * * *")
    public void nightlyReconcile() {
        alertOrchestrationService.reconcileWithoutEmail();
    }
}
