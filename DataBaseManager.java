package com.userdatabase;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DataBaseManager.java
 * Handles all direct interactions with the MySQL database using JDBC.
 */
public class DataBaseManager {

    private Connection connection;

    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/SMS_Z?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root"; 
    private static final String DB_PASSWORD = "Password"; 

    public void connect() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            System.out.println("Attempting to connect to database...");
            connection = DriverManager.getConnection(JDBC_URL, DB_USER, DB_PASSWORD);
            System.out.println("DatabaseManager: Connection successful to SMS_Z.");
        } catch (ClassNotFoundException e) {
            System.err.println("FATAL ERROR: MySQL JDBC Driver not found. Check your Maven pom.xml.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("DatabaseManager Error: Failed to connect to the database.");
            System.err.println("Action Required: Ensure MySQL Server is running and credentials are correct.");
            e.printStackTrace();
        }
    }

    public void disconnect() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Database connection closed.");
            } catch (SQLException e) {
                System.err.println("Error closing database connection: " + e.getMessage());
            }
        }
    }

    /**
     * Authenticates an employee by ID and SSN and retrieves their full record.
     */
    public Employee authenticateUser(int empid, String ssn) {
        String sql = "SELECT empid, firstname, lastname, ssn, is_hr_admin FROM employees WHERE empid = ? AND ssn = ?";
        
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setInt(1, empid);
            statement.setString(2, ssn);
            
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    // Login successful: return the minimally created Employee object
                    return new Employee(
                        rs.getInt("empid"),
                        rs.getString("firstname"),
                        rs.getString("lastname"),
                        rs.getString("ssn"),
                        rs.getBoolean("is_hr_admin")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Database error during authentication: " + e.getMessage());
            e.printStackTrace();
        }
        return null; // Authentication failed or database error occurred
    }

    /**
     * Retrieves the complete, detailed record for a single employee ID.
     * This is used for viewing (General Employee - Req 3) and editing (HR Admin - Req 4).
     */
    public Employee getEmployeeDetails(int empid) {
        String sql = "SELECT empid, firstname, lastname, ssn, dob, division, jobtitle, employee_status, salary, is_hr_admin FROM employees WHERE empid = ?";
        
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, empid);
            
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    // Return the fully populated Employee object using the Full Constructor
                    return new Employee(
                        rs.getInt("empid"),
                        rs.getString("firstname"),
                        rs.getString("lastname"),
                        rs.getString("ssn"),
                        rs.getBoolean("is_hr_admin"),
                        rs.getString("dob"), 
                        rs.getString("division"),
                        rs.getString("jobtitle"),
                        rs.getString("employee_status"),
                        rs.getDouble("salary")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Database error retrieving employee details for ID " + empid + ": " + e.getMessage());
            e.printStackTrace();
        }
        return null; // Employee not found or database error
    }

    /**
     * Retrieves a list of all employees for the dashboard display.
     */
    public List<Employee> getAllEmployees() {
        return searchEmployees(null, null, null, null);
    }
    
    /**
     * Search for employees using various criteria (name, DOB, SSN, empid).
     */
    public List<Employee> searchEmployees(String name, String dob, String ssn, Integer empid) {
        List<Employee> employees = new ArrayList<>();
        StringBuilder sqlBuilder = new StringBuilder("SELECT empid, firstname, lastname, is_hr_admin FROM employees WHERE 1=1");
        
        // 1. Employee ID
        if (empid != null) {
            sqlBuilder.append(" AND empid = ").append(empid);
        }
        
        // 2. SSN 
        if (ssn != null && !ssn.trim().isEmpty()) {
            sqlBuilder.append(" AND ssn = '").append(ssn.trim()).append("'");
        }

        // 3. Name 
        if (name != null && !name.trim().isEmpty()) {
            String likeName = "%" + name.trim() + "%";
            sqlBuilder.append(" AND (firstname LIKE '").append(likeName).append("' OR lastname LIKE '").append(likeName).append("')");
        }

        // 4. DOB 
        if (dob != null && !dob.trim().isEmpty()) {
            sqlBuilder.append(" AND dob = '").append(dob.trim()).append("'"); 
        }

        String finalSql = sqlBuilder.toString();
        try (PreparedStatement statement = connection.prepareStatement(finalSql)) {
            
            try (ResultSet rs = statement.executeQuery()) {
                
                while (rs.next()) {
                    // We only load minimal data for the dashboard table view
                    Employee emp = new Employee(
                        rs.getInt("empid"),
                        rs.getString("firstname"),
                        rs.getString("lastname"),
                        null, 
                        rs.getBoolean("is_hr_admin")
                    );
                    employees.add(emp);
                }
            }
        } catch (SQLException e) {
            System.err.println("Database error retrieving employee list: " + e.getMessage());
            e.printStackTrace();
        }
        return employees;
    }
}