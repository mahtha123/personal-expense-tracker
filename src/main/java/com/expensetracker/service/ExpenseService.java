package com.expensetracker.service;

import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

public final class ExpenseService {
    private static final BigDecimal ZERO_USD = BigDecimal.ZERO.setScale(2);

    private final Map<Long, Expense> expenses = new LinkedHashMap<>();
    private long lastId;

    public Expense addExpense(String description, BigDecimal amount, Category category, LocalDate date) {
        long id = Math.incrementExact(lastId);
        Expense expense = new Expense(id, description, amount, category, date);
        expenses.put(id, expense);
        lastId = id;
        return expense;
    }

    public List<Expense> listExpenses() {
        return List.copyOf(expenses.values());
    }

    public List<Expense> filterByCategory(Category category) {
        Objects.requireNonNull(category, "Category is required.");
        List<Expense> matches = new ArrayList<>();
        for (Expense expense : expenses.values()) {
            if (expense.getCategory() == category) {
                matches.add(expense);
            }
        }
        return List.copyOf(matches);
    }

    public BigDecimal totalExpenses() {
        BigDecimal total = ZERO_USD;
        for (Expense expense : expenses.values()) {
            total = total.add(expense.getAmount());
        }
        return total;
    }

    public Map<YearMonth, BigDecimal> monthlySummary() {
        Map<YearMonth, BigDecimal> totals = new TreeMap<>();
        for (Expense expense : expenses.values()) {
            YearMonth month = YearMonth.from(expense.getDate());
            totals.merge(month, expense.getAmount(), BigDecimal::add);
        }
        return Collections.unmodifiableMap(totals);
    }

    public Map<Category, BigDecimal> categorySummary() {
        Map<Category, BigDecimal> totals = new EnumMap<>(Category.class);
        for (Expense expense : expenses.values()) {
            totals.merge(expense.getCategory(), expense.getAmount(), BigDecimal::add);
        }
        return Collections.unmodifiableMap(totals);
    }

    public boolean deleteExpense(long id) {
        return expenses.remove(id) != null;
    }
}
