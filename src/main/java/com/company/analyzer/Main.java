package com.company.analyzer;

import com.company.analyzer.model.Employee;
import com.company.analyzer.service.EmployeeAnalyzer;
import com.company.analyzer.util.CsvReader;

import java.io.IOException;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        String filePath = "src/main/resources/employees.csv";

        List<Employee> employees;
        try {
            employees = new CsvReader().readFromFile(filePath);
        } catch (IOException e) {
            System.err.println("Failed to read employee data: " + e.getMessage());
            System.exit(1);
            return;
        }

        System.out.println("Loaded " + employees.size() + " employee(s).\n");

        EmployeeAnalyzer analyzer = new EmployeeAnalyzer(employees);

        printSection("Managers earning less than they should (< 20% above avg subordinate salary)",
                analyzer.findManagersUnderpaid());

        printSection("Managers earning more than they should (> 50% above avg subordinate salary)",
                analyzer.findManagersOverpaid());

        printSection("Employees with a reporting line that is too long (> 4 managers between them and CEO)",
                analyzer.findEmployeesWithLongReportingLine());
    }

    private static void printSection(String heading, List<String> items) {
        System.out.println("=".repeat(80));
        System.out.println(heading);
        System.out.println("=".repeat(80));
        if (items.isEmpty()) {
            System.out.println("  (none)");
        } else {
            items.forEach(line -> System.out.println("  - " + line));
        }
        System.out.println();
    }
}
