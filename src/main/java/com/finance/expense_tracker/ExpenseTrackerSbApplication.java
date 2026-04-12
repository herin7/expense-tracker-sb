package com.finance.expense_tracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class ExpenseTrackerSbApplication {

    public static void main(String[] args) {
        SpringApplication.run(ExpenseTrackerSbApplication.class, args);
    }
}