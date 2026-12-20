# Copilot Instructions

## Project Overview

Java 21 academic assignment (Project 06) — a `Camp` class that manages a sorted array of `Student` objects. Uses Maven for build, test, and style enforcement. Source files live at the **project root** (not `src/main/java`).

## Build, Test, and Lint Commands

```bash
# Build + checkstyle
mvn -B package checkstyle:check --file pom.xml

# Run all tests
mvn test

# Run a single test method
mvn test -Dtest="CampTester#add_toEmptyCamp_returnsTrue"

# Run checkstyle only
mvn checkstyle:check

# Run the main demo
mvn compile exec:java -Dexec.mainClass=Main
```

## Architecture

- **`Student.java`** — data class: `_id` (String) and `_name` (String), `toString()` returns `"id - name"`.
- **`Camp.java`** — core logic: wraps a fixed-size `Student[]` array (`_students`) and an `_size` counter. The array is kept **sorted by ID** at all times via insertion sort in `add()`.
- **`CampTester.java`** — JUnit 4 test suite (`org.junit.Test`, `org.junit.Assert`); `*Tester.java` files are the test pattern Maven expects.
- **`Main.java`** — demo driver, not tested.

## Key Conventions

- **Instance variables use `_` prefix** — e.g., `_name`, `_id`, `_students`, `_size`.
- **Test file naming**: test files must match `*Tester.java` (not `*Test.java`) to be picked up by the Maven Surefire and compiler configuration.
- **Test method naming**: `methodName_condition_expectedResult` (e.g., `add_campFull_returnsFalse`). Each test has a one-line Javadoc.
- **Checkstyle**: Google Java Style Guide enforced via `.github/google_checks.xml`. `*Tester.java` files are excluded from style checks.
- **Non-standard Maven layout**: `<sourceDirectory>` and `<testSourceDirectory>` are both set to `${project.basedir}` (the root). Do not move files into `src/`.
- **`printByNames()`** must sort a copy — never mutate `_students` order; `toString()` depends on ID-sorted order.
- **CI branches**: `main`, `testSolution`, and `testSolutionJunit4`.
