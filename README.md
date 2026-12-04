# Personal Expense Tracker

[![Java CI](https://github.com/mahtha123/personal-expense-tracker/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/mahtha123/personal-expense-tracker/actions/workflows/ci.yml)

A Java 17 command-line app for recording USD expenses and reviewing spending by month and category. It uses the Java standard library at runtime and JUnit 5 for tests.

## Features

- Add an expense with a description, amount, category, and date. The app assigns a positive numeric ID.
- View all expenses in entry order or filter by category.
- Calculate the overall total and view monthly and category spending summaries.
- Delete an expense by ID.
- Recover from invalid input through the menu and exit cleanly when input ends.

Enter amounts as plain decimals such as `12.50`, dates in ISO format such as `2026-12-02`, and a category from the list shown at the prompt. Category names are case-insensitive. Amounts must be positive and exactly representable in cents. Expenses and IDs are kept in memory and reset when the app exits.

## Run the app

Use JDK 17 and Maven. From the project root, with `mvn` available on your path, run:

```sh
mvn compile
java -cp target/classes com.expensetracker.Main
```

In IntelliJ IDEA, open the project as a Maven project, set the Project SDK to JDK 17, and run the `main` method in [Main.java](src/main/java/com/expensetracker/Main.java).

### Example session

Choose `1` and enter `Lunch`, `12.50`, `FOOD`, and `2026-12-02`. Choose `4` to see `Total expenses: $12.50`, `5` to see the December 2026 total, or `6` to see the total for food. Choose `0` to exit.

## Run the tests

```sh
mvn test
```

If Maven is unavailable in your shell, use IntelliJ's **Maven** tool window. Select the bundled Maven distribution and JDK 17 for the Maven runner, then run **Lifecycle → test**.

The suite covers model validation, exact USD arithmetic, ID assignment, deletion, summary ordering, and scripted console workflows.

## Architecture

| Component | Responsibility |
| --- | --- |
| [`Main`](src/main/java/com/expensetracker/Main.java) | Creates the service and connects the console UI to standard input and output. |
| [`ConsoleUi`](src/main/java/com/expensetracker/ui/ConsoleUi.java) | Dispatches menu choices, parses user input, and formats results. Injected input and output let tests exercise the menu with scripted commands. |
| [`ExpenseService`](src/main/java/com/expensetracker/service/ExpenseService.java) | Assigns IDs, stores expenses in a `LinkedHashMap`, and calculates totals and summaries from current entries. |
| [`Expense`](src/main/java/com/expensetracker/model/Expense.java) and [`Category`](src/main/java/com/expensetracker/model/Category.java) | Define the immutable expense and supported categories. The model enforces valid IDs, required fields, and exact-cent USD amounts with `BigDecimal`. |

The map preserves entry order and supports direct lookup by ID. Monthly summaries use `YearMonth` keys in chronological order. The service returns read-only snapshots so callers can display results without changing stored data.
