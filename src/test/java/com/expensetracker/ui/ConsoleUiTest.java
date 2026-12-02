package com.expensetracker.ui;

import com.expensetracker.service.ExpenseService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConsoleUiTest {
    private final ExpenseService service = new ExpenseService();

    @Test
    void runsAllExpenseCommands() {
        String output = runSession("""
                1
                Lunch
                12.50
                food
                2026-12-02
                2
                3
                FOOD
                4
                5
                6
                7
                1
                2
                0
                """);

        assertTrue(output.contains("Added expense #1."));
        assertEquals(2, output.lines()
                .filter(line -> line.contains("#1 | 2026-12-02 | FOOD | $12.50 | Lunch"))
                .count());
        assertTrue(output.contains("Total expenses: $12.50"));
        assertTrue(output.contains("2026-12 | $12.50"));
        assertTrue(output.contains("FOOD | $12.50"));
        assertTrue(output.contains("Deleted expense #1."));
        assertTrue(output.contains("No expenses found."));
        assertTrue(output.stripTrailing().endsWith("Goodbye."));
        assertTrue(service.listExpenses().isEmpty());
    }

    @Test
    void recoversFromInvalidOptionsCategoriesAndIds() {
        String output = runSession("wrong\n3\nunknown\n7\nabc\n7\n0\n7\n10\n4\n0\n");

        assertTrue(output.contains("Invalid option."));
        assertTrue(output.contains("Choose a category from the list."));
        assertEquals(2, output.lines()
                .filter(line -> line.contains("Enter a positive whole-number ID."))
                .count());
        assertTrue(output.contains("Expense #10 was not found."));
        assertTrue(output.contains("Total expenses: $0.00"));
    }

    @ParameterizedTest
    @CsvSource({
            "bad, Enter the amount as a decimal",
            "1E100, Enter the amount as a decimal",
            "1.001, USD amount must be representable in whole cents",
            "0, Amount must be positive",
            "-1.00, Amount must be positive"
    })
    void rejectsInvalidAmountsBeforePromptingForCategory(String amount, String message) {
        String output = runSession("1\nLunch\n" + amount + "\n4\n0\n");

        assertTrue(output.contains(message));
        assertFalse(output.contains("Category: "));
        assertTrue(output.contains("Total expenses: $0.00"));
        assertTrue(service.listExpenses().isEmpty());
    }

    @Test
    void rejectsBlankDescriptionsBeforePromptingForAmount() {
        String output = runSession("1\n \t\n4\n0\n");

        assertTrue(output.contains("Description must not be blank."));
        assertFalse(output.contains("Amount in USD"));
        assertTrue(output.contains("Total expenses: $0.00"));
        assertTrue(service.listExpenses().isEmpty());
    }

    @Test
    void rejectsInvalidDatesAndReturnsToMenu() {
        String output = runSession("1\nLunch\n1.00\nFOOD\n2026-02-30\n4\n0\n");

        assertTrue(output.contains("Enter a valid date"));
        assertTrue(output.contains("Total expenses: $0.00"));
        assertTrue(service.listExpenses().isEmpty());
    }

    @Test
    void exitsCleanlyWhenInputEndsMidAdd() {
        String output = runSession("1\nLunch\n12.50\nFOOD\n");

        assertTrue(output.contains("Input ended."));
        assertTrue(output.stripTrailing().endsWith("Goodbye."));
        assertTrue(service.listExpenses().isEmpty());
    }

    private String runSession(String commands) {
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        try (PrintStream output = new PrintStream(captured, true, StandardCharsets.UTF_8)) {
            new ConsoleUi(service, new StringReader(commands), output).run();
        }
        return captured.toString(StandardCharsets.UTF_8);
    }
}
