package com.finance.expense_tracker;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ExpenseScheduler {

    private final ExpenseService expenseService;
    private final EmailService emailService;

    private long lastEmailTime = 0; // ⏱ control email timing

    public ExpenseScheduler(ExpenseService expenseService, EmailService emailService) {
        this.expenseService = expenseService;
        this.emailService = emailService;
    }

    @Scheduled(fixedDelay = 10000) // every 10 sec
    public void checkAlertsAutomatically() {

        synchronized (this) {

            System.out.println("Checking alerts...");

            String alert = expenseService.checkAlert();
            String categoryAlert = expenseService.checkCategoryAlert();

            System.out.println(alert);
            System.out.println(categoryAlert);

            long currentTime = System.currentTimeMillis();

            // ⏱ send email only every 30 sec
            if (currentTime - lastEmailTime > 30000) {

                StringBuilder message = new StringBuilder();

                if (alert != null && alert.contains("Warning")) {
                    message.append(alert);
                }

                if (categoryAlert != null) {
                    message.append("\n").append(categoryAlert);
                }

                if (!message.toString().isEmpty()) {
                    emailService.sendEmail(message.toString());
                    lastEmailTime = currentTime;
                }
            }
        }
    }
}