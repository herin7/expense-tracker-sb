package com.finance.expense_tracker.model;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class Expense {

    private Long id;
    private long userId = 1L;
    private String title;
    private double amount;
    private String category;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    public Expense() {
    }

    public Expense(Long id, long userId, String title, double amount, String category, LocalDate date) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.date = date;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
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
