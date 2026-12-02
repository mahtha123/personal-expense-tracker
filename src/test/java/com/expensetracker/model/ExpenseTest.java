package com.expensetracker.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ExpenseTest {
    private static final LocalDate DATE = LocalDate.of(2026, 12, 2);
    private static final BigDecimal AMOUNT = new BigDecimal("12.50");

    @Test
    void exposesAllExpenseFields() {
        Expense expense = new Expense(1L, "Lunch", AMOUNT, Category.FOOD, DATE);

        assertAll(
                () -> assertEquals(1L, expense.getId()),
                () -> assertEquals("Lunch", expense.getDescription()),
                () -> assertEquals(AMOUNT, expense.getAmount()),
                () -> assertEquals(Category.FOOD, expense.getCategory()),
                () -> assertEquals(DATE, expense.getDate())
        );
    }

    @Test
    void normalizesExactAmountsToTwoDecimalPlaces() {
        Expense wholeDollars = new Expense(1L, "Lunch", new BigDecimal("12"), Category.FOOD, DATE);
        Expense trailingZeros = new Expense(2L, "Lunch", new BigDecimal("12.5000"), Category.FOOD, DATE);
        Expense oneCent = new Expense(3L, "Lunch", new BigDecimal("0.01"), Category.FOOD, DATE);

        assertAll(
                () -> assertEquals(new BigDecimal("12.00"), wholeDollars.getAmount()),
                () -> assertEquals(AMOUNT, trailingZeros.getAmount()),
                () -> assertEquals(new BigDecimal("0.01"), oneCent.getAmount())
        );
    }

    @ParameterizedTest
    @ValueSource(longs = {0L, -1L})
    void rejectsNonPositiveIds(long id) {
        assertThrows(IllegalArgumentException.class,
                () -> new Expense(id, "Lunch", AMOUNT, Category.FOOD, DATE));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "\t\n"})
    void rejectsBlankDescriptions(String description) {
        assertThrows(IllegalArgumentException.class,
                () -> new Expense(1L, description, AMOUNT, Category.FOOD, DATE));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0.00", "-0.01", "12.501", "0.001"})
    void rejectsNonPositiveAmountsAndFractionalCents(String amount) {
        assertThrows(IllegalArgumentException.class,
                () -> new Expense(1L, "Lunch", new BigDecimal(amount), Category.FOOD, DATE));
    }

    @Test
    void rejectsNullRequiredFields() {
        assertAll(
                () -> assertThrows(NullPointerException.class,
                        () -> new Expense(1L, null, AMOUNT, Category.FOOD, DATE)),
                () -> assertThrows(NullPointerException.class,
                        () -> new Expense(1L, "Lunch", null, Category.FOOD, DATE)),
                () -> assertThrows(NullPointerException.class,
                        () -> new Expense(1L, "Lunch", AMOUNT, null, DATE)),
                () -> assertThrows(NullPointerException.class,
                        () -> new Expense(1L, "Lunch", AMOUNT, Category.FOOD, null))
        );
    }
}
