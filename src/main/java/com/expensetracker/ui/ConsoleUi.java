package com.expensetracker.ui;

import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import com.expensetracker.service.ExpenseService;

import java.io.BufferedReader;
import java.io.EOFException;
import java.io.IOException;
import java.io.PrintStream;
import java.io.Reader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

public final class ConsoleUi {
    private static final Pattern DECIMAL_AMOUNT = Pattern.compile("[+-]?(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)");
    private static final String MENU = """

            Personal Expense Tracker
            1. Add expense
            2. View all expenses
            3. Filter by category
            4. Show total expenses
            5. Show monthly summary
            6. Show category summary
            7. Delete expense
            0. Exit
            """;

    private final ExpenseService service;
    private final BufferedReader input;
    private final PrintStream output;

    public ConsoleUi(ExpenseService service, Reader input, PrintStream output) {
        this.service = service;
        this.input = new BufferedReader(input);
        this.output = output;
    }

    public void run() {
        try {
            while (true) {
                output.print(MENU);
                String choice = readLine("Choose an option: ");
                if (choice.equals("0")) {
                    break;
                }
                try {
                    switch (choice) {
                        case "1" -> addExpense();
                        case "2" -> printExpenses(service.listExpenses());
                        case "3" -> printExpenses(service.filterByCategory(readCategory()));
                        case "4" -> output.println("Total expenses: " + formatUsd(service.totalExpenses()));
                        case "5" -> printSummary("Monthly summary", service.monthlySummary());
                        case "6" -> printSummary("Category summary", service.categorySummary());
                        case "7" -> deleteExpense();
                        default -> output.println("Invalid option. Choose a number from 0 to 7.");
                    }
                } catch (IllegalArgumentException exception) {
                    output.println("Invalid input: " + exception.getMessage());
                }
            }
        } catch (EOFException exception) {
            output.println("Input ended.");
        } catch (IOException exception) {
            output.println("Could not read input.");
        }
        output.println("Goodbye.");
    }

    private void addExpense() throws IOException {
        String description = readLine("Description: ");
        Expense.validateDescription(description);
        String amountText = readLine("Amount in USD (e.g. 12.50): ");
        if (!DECIMAL_AMOUNT.matcher(amountText).matches()) {
            throw new IllegalArgumentException("Enter the amount as a decimal, such as 12.50.");
        }
        BigDecimal amount = new BigDecimal(amountText);
        Expense.validateAmount(amount);
        Category category = readCategory();
        LocalDate date = readDate();
        Expense expense = service.addExpense(description, amount, category, date);
        output.println("Added expense #" + expense.getId() + ".");
    }

    private Category readCategory() throws IOException {
        output.println("Categories: " + Arrays.toString(Category.values()));
        String category = readLine("Category: ").toUpperCase(Locale.ROOT);
        try {
            return Category.valueOf(category);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Choose a category from the list.", exception);
        }
    }

    private LocalDate readDate() throws IOException {
        String date = readLine("Date (YYYY-MM-DD): ");
        try {
            return LocalDate.parse(date);
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("Enter a valid date in YYYY-MM-DD format.", exception);
        }
    }

    private void deleteExpense() throws IOException {
        String idText = readLine("Expense ID: ");
        long id;
        try {
            id = Long.parseLong(idText);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Enter a positive whole-number ID.", exception);
        }
        if (id <= 0) {
            throw new IllegalArgumentException("Enter a positive whole-number ID.");
        }
        if (service.deleteExpense(id)) {
            output.println("Deleted expense #" + id + ".");
        } else {
            output.println("Expense #" + id + " was not found.");
        }
    }

    private String readLine(String prompt) throws IOException {
        output.print(prompt);
        output.flush();
        String line = input.readLine();
        if (line == null) {
            throw new EOFException();
        }
        return line.strip();
    }

    private void printExpenses(List<Expense> expenses) {
        if (expenses.isEmpty()) {
            output.println("No expenses found.");
        }
        for (Expense expense : expenses) {
            output.printf("#%d | %s | %s | %s | %s%n", expense.getId(), expense.getDate(),
                    expense.getCategory(), formatUsd(expense.getAmount()), expense.getDescription());
        }
    }

    private void printSummary(String heading, Map<?, BigDecimal> summary) {
        output.println(heading);
        if (summary.isEmpty()) {
            output.println("No expenses found.");
        }
        summary.forEach((group, total) -> output.printf("%s | %s%n", group, formatUsd(total)));
    }

    private String formatUsd(BigDecimal amount) {
        return "$" + amount.toPlainString();
    }
}
