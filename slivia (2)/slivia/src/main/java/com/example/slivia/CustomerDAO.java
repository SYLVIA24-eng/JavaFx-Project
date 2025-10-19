package com.example.slivia;

import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    public boolean addCustomer(Customer customer) {
        String sql = "INSERT INTO customers(customer_id, name, address, meter_number, registration_date) VALUES(?,?,?,?,?)";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, customer.getCustomerId());
            pstmt.setString(2, customer.getName());
            pstmt.setString(3, customer.getAddress());
            pstmt.setString(4, customer.getMeterNumber());
            pstmt.setString(5, LocalDate.now().format(DATE_FORMATTER));
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error adding customer: " + e.getMessage());
            return false;
        }
    }

    public List<Customer> getAllCustomers() {
        String sql = "SELECT * FROM customers ORDER BY name";
        List<Customer> customers = new ArrayList<>();

        try (Connection conn = DatabaseConnection.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Customer customer = new Customer();
                customer.setCustomerId(rs.getString("customer_id"));
                customer.setName(rs.getString("name"));
                customer.setAddress(rs.getString("address"));
                customer.setMeterNumber(rs.getString("meter_number"));

                // Fix date parsing
                String dateStr = rs.getString("registration_date");
                if (dateStr != null) {
                    try {
                        LocalDate date = LocalDate.parse(dateStr, DATE_FORMATTER);
                        customer.setRegistrationDate(date);
                    } catch (Exception e) {
                        System.out.println("Error parsing date: " + dateStr);
                        customer.setRegistrationDate(LocalDate.now());
                    }
                } else {
                    customer.setRegistrationDate(LocalDate.now());
                }
                customers.add(customer);
            }
        } catch (SQLException e) {
            System.out.println("Error getting customers: " + e.getMessage());
        }
        return customers;
    }

    public Customer getCustomerById(String customerId) {
        String sql = "SELECT * FROM customers WHERE customer_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, customerId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Customer customer = new Customer();
                customer.setCustomerId(rs.getString("customer_id"));
                customer.setName(rs.getString("name"));
                customer.setAddress(rs.getString("address"));
                customer.setMeterNumber(rs.getString("meter_number"));

                // Fix date parsing
                String dateStr = rs.getString("registration_date");
                if (dateStr != null) {
                    try {
                        LocalDate date = LocalDate.parse(dateStr, DATE_FORMATTER);
                        customer.setRegistrationDate(date);
                    } catch (Exception e) {
                        System.out.println("Error parsing date: " + dateStr);
                        customer.setRegistrationDate(LocalDate.now());
                    }
                } else {
                    customer.setRegistrationDate(LocalDate.now());
                }
                return customer;
            }
        } catch (SQLException e) {
            System.out.println("Error getting customer: " + e.getMessage());
        }
        return null;
    }

    // Update the searchCustomers method too
    public List<Customer> searchCustomers(String searchTerm) {
        String sql = "SELECT * FROM customers WHERE customer_id LIKE ? OR name LIKE ? ORDER BY name";
        List<Customer> customers = new ArrayList<>();

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String likeTerm = "%" + searchTerm + "%";
            pstmt.setString(1, likeTerm);
            pstmt.setString(2, likeTerm);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Customer customer = new Customer();
                customer.setCustomerId(rs.getString("customer_id"));
                customer.setName(rs.getString("name"));
                customer.setAddress(rs.getString("address"));
                customer.setMeterNumber(rs.getString("meter_number"));

                // Fix date parsing
                String dateStr = rs.getString("registration_date");
                if (dateStr != null) {
                    try {
                        LocalDate date = LocalDate.parse(dateStr, DATE_FORMATTER);
                        customer.setRegistrationDate(date);
                    } catch (Exception e) {
                        System.out.println("Error parsing date: " + dateStr);
                        customer.setRegistrationDate(LocalDate.now());
                    }
                } else {
                    customer.setRegistrationDate(LocalDate.now());
                }
                customers.add(customer);
            }
        } catch (SQLException e) {
            System.out.println("Error searching customers: " + e.getMessage());
        }
        return customers;
    }

    // Keep other methods the same (updateCustomer, deleteCustomer, customerExists)
    public boolean updateCustomer(Customer customer) {
        String sql = "UPDATE customers SET name = ?, address = ?, meter_number = ? WHERE customer_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, customer.getName());
            pstmt.setString(2, customer.getAddress());
            pstmt.setString(3, customer.getMeterNumber());
            pstmt.setString(4, customer.getCustomerId());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error updating customer: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteCustomer(String customerId) {
        String sql = "DELETE FROM customers WHERE customer_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, customerId);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error deleting customer: " + e.getMessage());
            return false;
        }
    }

    public boolean customerExists(String customerId) {
        String sql = "SELECT 1 FROM customers WHERE customer_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, customerId);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            System.out.println("Error checking customer: " + e.getMessage());
            return false;
        }
    }
}