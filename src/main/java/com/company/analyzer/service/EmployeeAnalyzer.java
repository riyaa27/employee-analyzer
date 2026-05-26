package com.company.analyzer.service;

import com.company.analyzer.model.Employee;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Analyzes the organizational structure.
 * Rules:
 *  - Manager must earn >= 20% above avg direct subordinate salary.
 *  - Manager must earn <= 50% above avg direct subordinate salary.
 *  - Employee must NOT have more than 4 managers between them and the CEO.
 * CEO and the employee themselves are NOT counted — only intermediate managers.
 */
public class EmployeeAnalyzer {

    private static final double MIN_FACTOR = 1.20;
    private static final double MAX_FACTOR = 1.50;
    private static final int MAX_REPORTING_DEPTH = 4;

    private final List<Employee> employees;
    private final Map<Integer, Employee> employeeById;
    private final Map<Integer, List<Employee>> directReportsByManagerId;

    public EmployeeAnalyzer(List<Employee> employees) {
        if (employees == null || employees.isEmpty()) {
            throw new IllegalArgumentException("Employee list must not be null or empty.");
        }
        this.employees = employees;
        this.employeeById = employees.stream()
                .collect(Collectors.toMap(Employee::getId, e -> e));
        this.directReportsByManagerId = employees.stream()
                .filter(e -> e.getManagerId() != null)
                .collect(Collectors.groupingBy(Employee::getManagerId));
    }

    /** Managers earning less than 20% above avg subordinate salary. */
    public List<String> findManagersUnderpaid() {
        List<String> results = new ArrayList<>();

        for (Employee manager : employees) {
            List<Employee> reports = directReportsByManagerId.get(manager.getId());
            if (reports == null || reports.isEmpty()) continue;

            double avgSubSalary = averageSalary(reports);
            double minRequired  = avgSubSalary * MIN_FACTOR;

            if (manager.getSalary() < minRequired) {
                double shortfall = minRequired - manager.getSalary();
                results.add(String.format(
                        "%s (id=%d) earns %.2f but should earn at least %.2f "
                        + "(%.2f less than minimum, which is 20%% above avg subordinate salary of %.2f)",
                        manager.getFullName(), manager.getId(),
                        manager.getSalary(), minRequired, shortfall, avgSubSalary));
            }
        }

        return results;
    }

    /** Managers earning more than 50% above avg subordinate salary. */
    public List<String> findManagersOverpaid() {
        List<String> results = new ArrayList<>();

        for (Employee manager : employees) {
            List<Employee> reports = directReportsByManagerId.get(manager.getId());
            if (reports == null || reports.isEmpty()) continue;

            double avgSubSalary = averageSalary(reports);
            double maxAllowed   = avgSubSalary * MAX_FACTOR;

            if (manager.getSalary() > maxAllowed) {
                double excess = manager.getSalary() - maxAllowed;
                results.add(String.format(
                        "%s (id=%d) earns %.2f but should earn at most %.2f "
                        + "(%.2f more than maximum, which is 50%% above avg subordinate salary of %.2f)",
                        manager.getFullName(), manager.getId(),
                        manager.getSalary(), maxAllowed, excess, avgSubSalary));
            }
        }

        return results;
    }

    /** Employees with more than 4 managers between them and the CEO. */
    public List<String> findEmployeesWithLongReportingLine() {
        List<String> results = new ArrayList<>();

        for (Employee employee : employees) {
            if (employee.isCeo()) continue;

            int managersBetween = countManagersBetweenAndCeo(employee);

            if (managersBetween > MAX_REPORTING_DEPTH) {
                int excess = managersBetween - MAX_REPORTING_DEPTH;
                results.add(String.format(
                        "%s (id=%d) has %d managers between them and the CEO (%d too many)",
                        employee.getFullName(), employee.getId(), managersBetween, excess));
            }
        }

        return results;
    }
    
    // Counts intermediate managers between the employee and the CEO.

    private int countManagersBetweenAndCeo(Employee employee) {
        int count = 0;
        Integer currentManagerId = employee.getManagerId();

        while (currentManagerId != null) {
            Employee manager = employeeById.get(currentManagerId);
            if (manager == null) {
                throw new IllegalStateException(
                        "Unknown managerId " + currentManagerId + " referenced by employee id=" + employee.getId());
            }
            if (manager.isCeo()) break; // stop — don't count the CEO
            count++;
            currentManagerId = manager.getManagerId();
        }

        return count;
    }

    private double averageSalary(List<Employee> group) {
        return group.stream().mapToDouble(Employee::getSalary).average().orElse(0.0);
    }
}
