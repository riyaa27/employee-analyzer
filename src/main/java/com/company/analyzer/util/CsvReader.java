package com.company.analyzer.util;

import com.company.analyzer.model.Employee;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads employee data from a CSV file.
 * Expected CSV format (with header): Id,firstName,lastName,salary,managerId
 */
public class CsvReader {

    public List<Employee> readFromFile(String filePath) throws IOException {
        List<Employee> employees = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                if (firstLine) { firstLine = false; continue; } // skip header
                employees.add(parseLine(line));
            }
        }

        return employees;
    }

    private Employee parseLine(String line) {
        String[] parts = line.split(",", -1);

        if (parts.length < 4) {
            throw new IllegalArgumentException("Invalid CSV line (expected at least 4 columns): " + line);
        }

        int     id        = Integer.parseInt(parts[0].trim());
        String  firstName = parts[1].trim();
        String  lastName  = parts[2].trim();
        double  salary    = Double.parseDouble(parts[3].trim());

        // managerId is optional; empty means this employee is the CEO
        Integer managerId = null;
        if (parts.length >= 5 && !parts[4].trim().isEmpty()) {
            managerId = Integer.parseInt(parts[4].trim());
        }

        return new Employee(id, firstName, lastName, salary, managerId);
    }
}
