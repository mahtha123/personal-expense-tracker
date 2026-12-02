# Learning log

## Maven setup and expense model

- **Progress.** Configured Java 17, JUnit Jupiter, and Maven Surefire. Implemented the immutable `Expense` model and the nine-value `Category` enum.
- **Concepts.** Constructor invariants, immutable fields, enums, `LocalDate`, exact USD arithmetic with `BigDecimal`, and parameterized tests.
- **Verification.** IntelliJ's bundled Maven ran `test` with JDK 17. All 12 tests passed, with no failures, errors, or skips.
- **Review.** The constructor enforces local invariants. Unique IDs across expenses belong to the service. The cent validation and normalization currently check precision in two places.
- **Interview practice.** Correctly explained immutable fields and defensive copying, exact-cent normalization and decimal comparison, and service-owned ID assignment. For the service test, verify both expenses remain in storage as well as checking that their IDs differ.
- **Follow-up.** Service phase approved and completed below.

### Interview questions

1. What guarantees make `Expense` immutable? What would change if the date field held a mutable `java.util.Date`?
2. For `12.50`, `12.5000`, and `12.501`, what should construction do in each case? How would you explain the difference between `BigDecimal.equals` and `compareTo` using these inputs?
3. Two expenses are constructed with ID `7`. Which class should detect the collision, and how would you test that behavior?

## Expense service

- **Progress.** Added service-owned IDs, insertion-order listing, category filtering, and deletion by ID.
- **Concepts.** `LinkedHashMap`, enum identity, read-only snapshots, and updating service state after validation.
- **Verification.** IntelliJ's bundled Maven ran `test` with JDK 17. All 18 tests passed, including six service tests.
- **Interview practice.** Correctly explained insertion order and expected constant-time deletion, view versus snapshot behavior, and why a failed add leaves the ID counter unchanged. Discussed the additional cost of shifting elements during an `ArrayList` deletion.
- **Follow-up.** Totals and summaries approved and completed below.

### Interview questions

1. Why does this service use a `LinkedHashMap`? How would an `ArrayList` change the cost of deleting by ID?
2. How would returning an unmodifiable view of the backing collection differ from returning the current snapshot after a later deletion?
3. Why does `addExpense` update `lastId` after constructing the expense? What would change if it incremented the field first?

## Totals and spending summaries

- **Progress.** Added exact USD totals, chronological monthly summaries, and category summaries in enum order.
- **Concepts.** `BigDecimal` accumulation, `YearMonth` grouping, `Map.merge`, `TreeMap`, `EnumMap`, and read-only snapshots.
- **Verification.** IntelliJ's bundled Maven ran `test` with JDK 17. All 23 tests passed, including five new aggregation tests.
- **Interview practice.** Correctly explained first and subsequent merges, chronological `YearMonth` keys and logarithmic `TreeMap` updates, and cache updates after successful adds and deletes. Discussed removing empty summary groups when caching.
- **Follow-up.** Console phase approved and completed below.

### Interview questions

1. What does `Map.merge` do when a month appears for the first time, and what changes when a second expense falls in that month?
2. Why use `YearMonth` as the monthly key? How does a `TreeMap` affect the cost and order of the result?
3. What would change if the service cached running totals? How would you keep the cache correct after add and delete?

## Console UI

- **Progress.** Wired the menu into `Main`. Added all seven expense operations, exit, input validation, and clean handling of end-of-input.
- **Concepts.** Console input as a boundary, dependency injection with `Reader` and `PrintStream`, exception handling, and scripted tests using the real service.
- **Verification.** All 31 Maven tests passed with JDK 17, including eight console cases. A separate scripted run through `Main` exercised all seven operations and exited successfully.
- **Interview practice.** Correctly explained injected console I/O, the boundary between decimal syntax and exact-cent validation, and why EOF prevents a partial add. Use a successful add as a comparison when checking whether the service-call breakpoint is reached.
- **Follow-up.** Final review completed below.

### Interview questions

1. Why inject a reader and output stream into the UI? What state would tests have to manage if the UI read directly from `System.in`?
2. How would you decide whether an input rule belongs in the UI or in the model? Use decimal syntax and fractional cents as examples.
3. What happens if input ends halfway through adding an expense? Where would you put a breakpoint to verify storage is untouched?

## Portfolio review

- **Progress.** Added the README with features, architecture, an example session, and terminal and IntelliJ instructions.
- **Review.** No release-blocking issues found in the supported console workflow. A blank description and an invalid monetary value such as `12.501` are reported after the remaining add prompts.
- **Verification.** All 31 tests passed from a clean Maven build with JDK 17. The README's example session ran through `Main` and produced the documented totals.
- **Follow-up.** Addressed immediate input validation below.

## Immediate input validation

- **Progress.** The console now calls the model's description and amount checks immediately after reading each field. The constructor enforces the same rules for all callers.
- **Verification.** All 33 Maven tests passed on JDK 17. Console tests assert that invalid input skips the next prompt and leaves storage empty.
- **Interview practice.** Correctly explained why the constructor protects direct callers and how to verify prompt order and recovery with a scripted console test.
- **Follow-up.** Maintainer approved the final changes and authorized the initial local commit.

### Interview questions

1. Why should the constructor still validate fields after the console has checked them?
2. How would you test that the console rejects an input immediately, rather than only checking that it eventually prints an error?
