package com.expensetracker.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;

public final class Expense {
    private final long id;
    private final String description;
    private final BigDecimal amount;
    private final Category category;
    private final LocalDate date;

    public Expense(long id, String description, BigDecimal amount, Category category, LocalDate date) {
        if (id <= 0) {
            throw new IllegalArgumentException("Expense ID must be positive.");
        }
        validateDescription(description);
        validateAmount(amount);

        this.id = id;
        this.description = description;
        this.amount = amount.setScale(2, RoundingMode.UNNECESSARY);
        this.category = Objects.requireNonNull(category, "Category is required.");
        this.date = Objects.requireNonNull(date, "Date is required.");
    }

    public static void validateDescription(String description) {
        Objects.requireNonNull(description, "Description is required.");
        if (description.isBlank()) {
            throw new IllegalArgumentException("Description must not be blank.");
        }
    }

    public static void validateAmount(BigDecimal amount) {
        Objects.requireNonNull(amount, "Amount is required.");
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be positive.");
        }
        if (amount.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("USD amount must be representable in whole cents.");
        }
    }

    public long getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public Category getCategory() {
        return category;
    }

    public LocalDate getDate() {
        return date;
    }
}
