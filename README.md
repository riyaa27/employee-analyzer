# Employee Analyzer

A Java command-line tool that reads employee data from a CSV file and flags salary and reporting line issues in a company's org structure.

## What it checks

- Managers earning **less than 20% above** the average salary of their direct reports
- Managers earning **more than 50% above** the average salary of their direct reports
- Employees with **more than 4 managers** between themselves and the CEO

## How to run

**Build:**
```bash
mvn clean package
```

**Run:**
```bash
java -jar target/employee-analyzer-1.0.0.jar
```

**Tests:**
```bash
mvn test
```

## CSV format

```
Id,firstName,lastName,salary,managerId
123,Joe,Doe,60000,
124,Martin,Chekov,45000,123
125,Bob,Ronstad,47000,123
300,Alice,Hasacat,50000,124
305,Brett,Hardleaf,34000,300
```

- The header row is required.
- Leave `managerId` empty for the CEO.
- Supports up to 1000 employees.

## Assumptions

- There is exactly one CEO (the employee with no `managerId`).
- "Managers between employee and CEO" counts only the intermediate managers — not the employee or the CEO themselves. Example: `Employee → ManagerA → ManagerB → CEO` = 2 managers in between.
- Only managers (employees with at least one direct report) are checked against salary rules.

## Sample output

```
================================================================================
Managers earning less than they should (< 20% above avg subordinate salary)
================================================================================
  - Martin Chekov (id=124) earns 45000.00 but should earn at least 60000.00 (15000.00 less than minimum, which is 20% above avg subordinate salary of 50000.00)

================================================================================
Managers earning more than they should (> 50% above avg subordinate salary)
================================================================================
  (none)

================================================================================
Employees with a reporting line that is too long (> 4 managers between them and CEO)
================================================================================
  (none)
```

## Tech stack

- Java 11
- Maven
- JUnit 5
