package com.finance.expense_tracker;

import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

public class Expense {

    private Long id;
    private String title;
    private double amount;
    private String category;

    // ✅ FIXED: annotation added correctly here
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    // ✅ Default constructor
    public Expense() {
    }

    // ✅ Constructor
    public Expense(Long id, String title, double amount, String category, LocalDate date) {
        this.id = id;
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.date = date;
    }

    // ✅ Getters & Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }
}