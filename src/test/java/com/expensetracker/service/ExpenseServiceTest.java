package com.expensetracker.service;

import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExpenseServiceTest {
    private static final BigDecimal AMOUNT = new BigDecimal("12.50");
    private static final LocalDate DATE = LocalDate.of(2026, 12, 2);

    private final ExpenseService service = new ExpenseService();

    @Test
    void newTrackerListsNoExpenses() {
        assertTrue(service.listExpenses().isEmpty());
    }

    @Test
    void assignsDistinctIdsAndListsExpensesInInsertionOrder() {
        Expense lunch = service.addExpense("Lunch", AMOUNT, Category.FOOD, DATE);
        Expense fare = service.addExpense("Bus fare", AMOUNT, Category.TRANSPORTATION, DATE);

        assertTrue(lunch.getId() > 0);
        assertTrue(fare.getId() > 0);
        assertNotEquals(lunch.getId(), fare.getId());
        assertEquals(List.of(lunch, fare), service.listExpenses());
    }

    @Test
    void invalidExpenseDoesNotChangeStorageOrConsumeAnId() {
        Expense lunch = service.addExpense("Lunch", AMOUNT, Category.FOOD, DATE);

        assertThrows(IllegalArgumentException.class,
                () -> service.addExpense(" ", AMOUNT, Category.FOOD, DATE));
        assertEquals(List.of(lunch), service.listExpenses());

        Expense dinner = service.addExpense("Dinner", AMOUNT, Category.FOOD, DATE);
        assertEquals(lunch.getId() + 1, dinner.getId());
    }

    @Test
    void filtersByCategoryAndPreservesInsertionOrder() {
        Expense lunch = service.addExpense("Lunch", AMOUNT, Category.FOOD, DATE);
        service.addExpense("Bus fare", AMOUNT, Category.TRANSPORTATION, DATE);
        Expense dinner = service.addExpense("Dinner", AMOUNT, Category.FOOD, DATE);

        assertEquals(List.of(lunch, dinner), service.filterByCategory(Category.FOOD));
        assertTrue(service.filterByCategory(Category.HOUSING).isEmpty());
        assertThrows(NullPointerException.class, () -> service.filterByCategory(null));
    }

    @Test
    void returnsReadOnlySnapshots() {
        Expense lunch = service.addExpense("Lunch", AMOUNT, Category.FOOD, DATE);
        List<Expense> all = service.listExpenses();
        List<Expense> food = service.filterByCategory(Category.FOOD);

        assertThrows(UnsupportedOperationException.class, () -> all.remove(0));
        assertThrows(UnsupportedOperationException.class, () -> food.remove(0));

        service.deleteExpense(lunch.getId());
        assertEquals(List.of(lunch), all);
        assertEquals(List.of(lunch), food);
        assertTrue(service.listExpenses().isEmpty());
    }

    @Test
    void emptyTrackerHasZeroTotalAndEmptySummaries() {
        assertEquals(new BigDecimal("0.00"), service.totalExpenses());
        assertTrue(service.monthlySummary().isEmpty());
        assertTrue(service.categorySummary().isEmpty());
    }

    @Test
    void totalAddsDecimalAmountsExactly() {
        service.addExpense("Snack", new BigDecimal("0.10"), Category.FOOD, DATE);
        service.addExpense("Bus fare", new BigDecimal("0.20"), Category.TRANSPORTATION, DATE);

        assertEquals(new BigDecimal("0.30"), service.totalExpenses());
    }

    @Test
    void monthlySummaryCombinesDatesWithinAMonthAndSeparatesYears() {
        LocalDate priorYear = DATE.minusYears(1);
        service.addExpense("Lunch", AMOUNT, Category.FOOD, DATE);
        service.addExpense("Bus fare", AMOUNT, Category.TRANSPORTATION, DATE.plusDays(1));
        service.addExpense("Previous lunch", AMOUNT, Category.FOOD, priorYear);

        YearMonth earlier = YearMonth.from(priorYear);
        YearMonth later = YearMonth.from(DATE);
        Map<YearMonth, BigDecimal> summary = service.monthlySummary();

        assertEquals(Map.of(earlier, AMOUNT, later, new BigDecimal("25.00")), summary);
        assertEquals(List.of(earlier, later), List.copyOf(summary.keySet()));
        assertThrows(UnsupportedOperationException.class, () -> summary.remove(earlier));
    }

    @Test
    void categorySummaryCombinesExpensesAcrossMonthsInEnumOrder() {
        service.addExpense("Bus fare", AMOUNT, Category.TRANSPORTATION, DATE);
        service.addExpense("Lunch", AMOUNT, Category.FOOD, DATE);
        service.addExpense("Dinner", AMOUNT, Category.FOOD, DATE.plusMonths(1));

        Map<Category, BigDecimal> summary = service.categorySummary();

        assertEquals(Map.of(Category.FOOD, new BigDecimal("25.00"), Category.TRANSPORTATION, AMOUNT), summary);
        assertEquals(List.of(Category.FOOD, Category.TRANSPORTATION), List.copyOf(summary.keySet()));
        assertThrows(UnsupportedOperationException.class, () -> summary.remove(Category.FOOD));
    }

    @Test
    void deletionUpdatesAggregatesWhileExistingSnapshotsKeepTheirValues() {
        Expense lunch = service.addExpense("Lunch", AMOUNT, Category.FOOD, DATE);
        YearMonth month = YearMonth.from(DATE);
        Map<YearMonth, BigDecimal> monthlySnapshot = service.monthlySummary();
        Map<Category, BigDecimal> categorySnapshot = service.categorySummary();

        assertTrue(service.deleteExpense(lunch.getId()));

        assertEquals(new BigDecimal("0.00"), service.totalExpenses());
        assertTrue(service.monthlySummary().isEmpty());
        assertTrue(service.categorySummary().isEmpty());
        assertEquals(Map.of(month, AMOUNT), monthlySnapshot);
        assertEquals(Map.of(Category.FOOD, AMOUNT), categorySnapshot);
    }

    @Test
    void deletesOnlyTheMatchingExpenseAndDoesNotReuseItsId() {
        Expense lunch = service.addExpense("Lunch", AMOUNT, Category.FOOD, DATE);
        Expense fare = service.addExpense("Bus fare", AMOUNT, Category.TRANSPORTATION, DATE);

        assertTrue(service.deleteExpense(lunch.getId()));
        assertFalse(service.deleteExpense(lunch.getId()));
        assertFalse(service.deleteExpense(0));
        assertEquals(List.of(fare), service.listExpenses());

        Expense dinner = service.addExpense("Dinner", AMOUNT, Category.FOOD, DATE);
        assertNotEquals(lunch.getId(), dinner.getId());
        assertEquals(List.of(fare, dinner), service.listExpenses());
    }
}
