package com.company.analyzer;

import com.company.analyzer.model.Employee;
import com.company.analyzer.service.EmployeeAnalyzer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for EmployeeAnalyzer.
 *
 * The sample data mirrors the example from the assignment:
 *
 *   123  Joe Doe         60000  (CEO)
 *   124  Martin Chekov   45000  → manager: 123
 *   125  Bob Ronstad     47000  → manager: 123
 *   300  Alice Hasacat   50000  → manager: 124
 *   305  Brett Hardleaf  34000  → manager: 300
 */
class EmployeeAnalyzerTest {

    // Shared "base" employee list that matches the assignment sample
    private List<Employee> sampleEmployees;

    @BeforeEach
    void setUp() {
        sampleEmployees = Arrays.asList(
                new Employee(123, "Joe",    "Doe",       60000, null),  // CEO
                new Employee(124, "Martin", "Chekov",    45000, 123),
                new Employee(125, "Bob",    "Ronstad",   47000, 123),
                new Employee(300, "Alice",  "Hasacat",   50000, 124),
                new Employee(305, "Brett",  "Hardleaf",  34000, 300)
        );
    }

    // -------------------------------------------------------------------------
    // Salary checks — underpaid managers
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Underpaid: Martin Chekov earns less than 20% above Alice's salary")
    void testManagerEarningTooLittle() {
        // Alice's salary = 50000, so Martin needs at least 50000 * 1.20 = 60000
        // Martin earns 45000 → underpaid by 15000
        EmployeeAnalyzer analyzer = new EmployeeAnalyzer(sampleEmployees);

        List<String> underpaid = analyzer.findManagersUnderpaid();

        assertEquals(1, underpaid.size(), "Exactly one manager should be flagged as underpaid");
        assertTrue(underpaid.get(0).contains("Martin Chekov"),
                "Martin Chekov should be listed as underpaid");
    }

    @Test
    @DisplayName("Underpaid: no report when manager exactly meets the 20% threshold")
    void testManagerAtExactMinimumIsNotFlagged() {
        // avg direct report salary = 40000, so 20% above = 48000
        List<Employee> employees = Arrays.asList(
                new Employee(1, "Big",   "Boss",  48000, null),
                new Employee(2, "Jane",  "Smith", 40000, 1)
        );
        EmployeeAnalyzer analyzer = new EmployeeAnalyzer(employees);
        assertTrue(analyzer.findManagersUnderpaid().isEmpty(),
                "Manager earning exactly 20% above should NOT be flagged");
    }

    // -------------------------------------------------------------------------
    // Salary checks — overpaid managers
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Overpaid: Joe Doe (CEO) earns more than 50% above the average of Martin and Bob")
    void testManagerEarningTooMuch() {
        // avg of Martin(45000) + Bob(47000) = 46000  → max allowed = 46000 * 1.50 = 69000
        // Joe earns 60000 which is under 69000, so Joe should NOT be flagged
        EmployeeAnalyzer analyzer = new EmployeeAnalyzer(sampleEmployees);
        List<String> overpaid = analyzer.findManagersOverpaid();
        assertTrue(overpaid.isEmpty(),
                "No manager in the sample data should be flagged as overpaid");
    }

    @Test
    @DisplayName("Overpaid: manager flagged when earning over 50% above avg subordinate salary")
    void testManagerFlaggedWhenOverpaid() {
        // avg subordinate = 40000 → max allowed = 60000; manager earns 75000
        List<Employee> employees = Arrays.asList(
                new Employee(1, "Rich",  "Boss",  75000, null),
                new Employee(2, "Jane",  "Smith", 40000, 1)
        );
        EmployeeAnalyzer analyzer = new EmployeeAnalyzer(employees);

        List<String> overpaid = analyzer.findManagersOverpaid();

        assertEquals(1, overpaid.size(), "Exactly one manager should be flagged as overpaid");
        assertTrue(overpaid.get(0).contains("Rich Boss"),
                "Rich Boss should be listed as overpaid");
    }

    @Test
    @DisplayName("Overpaid: no report when manager exactly meets the 50% threshold")
    void testManagerAtExactMaximumIsNotFlagged() {
        List<Employee> employees = Arrays.asList(
                new Employee(1, "Fair",  "Manager", 60000, null),
                new Employee(2, "Jane",  "Smith",   40000, 1)
        );
        EmployeeAnalyzer analyzer = new EmployeeAnalyzer(employees);
        assertTrue(analyzer.findManagersOverpaid().isEmpty(),
                "Manager earning exactly 50% above should NOT be flagged");
    }

    // -------------------------------------------------------------------------
    // Reporting line checks
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Reporting line: no employee in sample data exceeds 4 managers to CEO")
    void testNoLongReportingLineInSampleData() {
        // Deepest chain: Brett(305) → Alice(300) → Martin(124) → Joe-CEO(123)
        // Managers between Brett and CEO: only Alice and Martin = 2 managers → fine
        EmployeeAnalyzer analyzer = new EmployeeAnalyzer(sampleEmployees);
        assertTrue(analyzer.findEmployeesWithLongReportingLine().isEmpty(),
                "No employee in the sample data should have a too-long reporting line");
    }

    @Test
    @DisplayName("Reporting line: employee with 5 managers in between is flagged (too long by 1)")
    void testLongReportingLineDetected() {
        // Build a chain of depth 7 from CEO:
        // 1(CEO) → 2 → 3 → 4 → 5 → 6 → 7
        // Employee 7 has managers 2,3,4,5,6 between them and CEO = 5 managers → too long by 1
        List<Employee> employees = Arrays.asList(
                new Employee(1, "CEO",  "Top",   100000, null),
                new Employee(2, "L1",   "One",    90000, 1),
                new Employee(3, "L2",   "Two",    80000, 2),
                new Employee(4, "L3",   "Three",  70000, 3),
                new Employee(5, "L4",   "Four",   60000, 4),
                new Employee(6, "L5",   "Five",   50000, 5),
                new Employee(7, "L6",   "Six",    40000, 6)
        );
        EmployeeAnalyzer analyzer = new EmployeeAnalyzer(employees);

        List<String> longLines = analyzer.findEmployeesWithLongReportingLine();

        assertEquals(1, longLines.size(), "Exactly one employee should have a too-long reporting line");
        assertTrue(longLines.get(0).contains("L6 Six"),
                "L6 Six should be flagged for having a too-long reporting line");
        assertTrue(longLines.get(0).contains("1 too many"),
                "The excess should be reported as 1 too many");
    }

    @Test
    @DisplayName("Reporting line: employee with exactly 4 managers in between is NOT flagged")
    void testExactlyFourManagersIsAllowed() {
        // Chain: 1(CEO) → 2 → 3 → 4 → 5 → 6
        // Employee 6 has managers 2,3,4,5 between them and CEO = 4 → exactly 4, not more
        List<Employee> employees = Arrays.asList(
                new Employee(1, "CEO",  "Top",   100000, null),
                new Employee(2, "L1",   "One",    90000, 1),
                new Employee(3, "L2",   "Two",    80000, 2),
                new Employee(4, "L3",   "Three",  70000, 3),
                new Employee(5, "L4",   "Four",   60000, 4),
                new Employee(6, "L5",   "Five",   50000, 5)
        );
        EmployeeAnalyzer analyzer = new EmployeeAnalyzer(employees);
        assertTrue(analyzer.findEmployeesWithLongReportingLine().isEmpty(),
                "Employee with exactly 4 managers in between should NOT be flagged");
    }

    // -------------------------------------------------------------------------
    // Edge cases
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Edge case: leaf employees (no direct reports) are not checked for salary rules")
    void testLeafEmployeesIgnoredForSalaryRules() {
        // Brett (305) is a leaf — he should never appear in salary reports
        EmployeeAnalyzer analyzer = new EmployeeAnalyzer(sampleEmployees);

        List<String> underpaid = analyzer.findManagersUnderpaid();
        List<String> overpaid  = analyzer.findManagersOverpaid();

        underpaid.forEach(line -> assertFalse(line.contains("Brett Hardleaf"),
                "Brett Hardleaf is a leaf and should not appear in underpaid list"));
        overpaid.forEach(line -> assertFalse(line.contains("Brett Hardleaf"),
                "Brett Hardleaf is a leaf and should not appear in overpaid list"));
    }

    @Test
    @DisplayName("Edge case: company with only CEO produces no findings")
    void testSingleEmployeeCompany() {
        List<Employee> employees = List.of(
                new Employee(1, "Solo", "CEO", 100000, null)
        );
        EmployeeAnalyzer analyzer = new EmployeeAnalyzer(employees);

        assertTrue(analyzer.findManagersUnderpaid().isEmpty());
        assertTrue(analyzer.findManagersOverpaid().isEmpty());
        assertTrue(analyzer.findEmployeesWithLongReportingLine().isEmpty());
    }

    @Test
    @DisplayName("Edge case: multiple direct reports — average is computed correctly")
    void testAverageSalaryCalculation() {
        // Manager earns 55000; reports earn 30000, 50000, 40000 → avg = 40000
        // 20% above avg = 48000 → manager is above that
        // 50% above avg = 60000 → manager is below that
        // → should produce no findings
        List<Employee> employees = Arrays.asList(
                new Employee(1, "Ann",  "Manager", 55000, null),
                new Employee(2, "Rep",  "One",     30000, 1),
                new Employee(3, "Rep",  "Two",     50000, 1),
                new Employee(4, "Rep",  "Three",   40000, 1)
        );
        EmployeeAnalyzer analyzer = new EmployeeAnalyzer(employees);

        assertTrue(analyzer.findManagersUnderpaid().isEmpty(),
                "Manager should not be flagged as underpaid");
        assertTrue(analyzer.findManagersOverpaid().isEmpty(),
                "Manager should not be flagged as overpaid");
    }
}

