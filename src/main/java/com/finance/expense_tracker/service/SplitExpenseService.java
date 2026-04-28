package com.finance.expense_tracker.service;

import com.finance.expense_tracker.model.SplitExpense;
import com.finance.expense_tracker.repository.SplitExpenseRepository;
import com.finance.expense_tracker.security.CurrentUserService;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class SplitExpenseService {

    private final SplitExpenseRepository splitExpenseRepository;
    private final CurrentUserService currentUserService;

    public SplitExpenseService(SplitExpenseRepository splitExpenseRepository, CurrentUserService currentUserService) {
        this.splitExpenseRepository = splitExpenseRepository;
        this.currentUserService = currentUserService;
    }

    public String save(String title, double totalAmount, String paidBy, String participantsCsv) {
        String normalizedTitle = normalize(title);
        String normalizedPaidBy = normalize(paidBy);
        List<String> participants = parseParticipants(participantsCsv);

        if (normalizedTitle.length() < 2) {
            return "Enter a valid split title.";
        }
        if (totalAmount <= 0) {
            return "Total amount should be greater than zero.";
        }
        if (normalizedPaidBy.length() < 2) {
            return "Enter who paid for this expense.";
        }
        if (participants.size() < 2) {
            return "Add at least 2 participants separated by commas.";
        }
        if (!participants.contains(normalizedPaidBy)) {
            participants.add(normalizedPaidBy);
        }

        SplitExpense splitExpense = new SplitExpense();
        splitExpense.setUserId(currentUserService.getUserIdOrThrow());
        splitExpense.setTitle(normalizedTitle);
        splitExpense.setTotalAmount(totalAmount);
        splitExpense.setPaidBy(normalizedPaidBy);
        splitExpense.setParticipantsCsv(String.join(", ", participants));
        splitExpenseRepository.insert(splitExpense);
        return null;
    }

    public List<SplitExpense> getAllForCurrentUser() {
        return splitExpenseRepository.findByUserId(currentUserService.getUserIdOrThrow());
    }

    public List<Map<String, Object>> settlementRows() {
        Map<String, Double> balances = new LinkedHashMap<>();

        for (SplitExpense row : getAllForCurrentUser()) {
            List<String> participants = parseParticipants(row.getParticipantsCsv());
            if (participants.isEmpty()) {
                continue;
            }
            double perHead = row.getTotalAmount() / participants.size();
            for (String person : participants) {
                balances.merge(person, -perHead, Double::sum);
            }
            balances.merge(row.getPaidBy(), row.getTotalAmount(), Double::sum);
        }

        return balances.entrySet().stream()
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .map(e -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("name", e.getKey());
                    item.put("balance", round(e.getValue()));
                    item.put("status", e.getValue() >= 0 ? "TO_RECEIVE" : "TO_PAY");
                    return item;
                })
                .collect(Collectors.toList());
    }

    private List<String> parseParticipants(String participantsCsv) {
        if (participantsCsv == null || participantsCsv.isBlank()) {
            return new ArrayList<>();
        }
        return Arrays.stream(participantsCsv.split(","))
                .map(this::normalize)
                .filter(v -> !v.isBlank())
                .distinct()
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().replaceAll("\\s+", " ");
    }

    private double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
