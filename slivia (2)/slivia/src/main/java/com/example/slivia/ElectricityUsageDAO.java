package com.example.slivia;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ElectricityUsageDAO {
    private Connection connection;

    public ElectricityUsageDAO() {
        connection = DatabaseConnection.connect();
    }


    public boolean recordUsage(ElectricityUsage usage) {
        String sql = "INSERT INTO electricity_usage(customer_id, usage_date, kwh_used, bill_amount, status) VALUES(?,?,?,?,?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, usage.getCustomerId());
            pstmt.setString(2, usage.getUsageDate());
            pstmt.setDouble(3, usage.getKwhUsed());
            pstmt.setDouble(4, usage.getBillAmount());
            pstmt.setString(5, usage.getStatus());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error recording usage: " + e.getMessage());
            return false;
        }
    }

    public List<ElectricityUsage> getUsageByCustomer(String customerId) {
        String sql = """
            SELECT u.*, c.name as customer_name 
            FROM electricity_usage u 
            LEFT JOIN customers c ON u.customer_id = c.customer_id 
            WHERE u.customer_id = ? 
            ORDER BY u.usage_date DESC
            """;
        List<ElectricityUsage> usageList = new ArrayList<>();

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, customerId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                ElectricityUsage usage = extractUsageFromResultSet(rs);
                usageList.add(usage);
            }
        } catch (SQLException e) {
            System.out.println("Error getting usage: " + e.getMessage());
        }
        return usageList;
    }

    public ElectricityUsage getLatestUsage(String customerId) {
        String sql = """
            SELECT u.*, c.name as customer_name 
            FROM electricity_usage u 
            LEFT JOIN customers c ON u.customer_id = c.customer_id 
            WHERE u.customer_id = ? 
            ORDER BY u.usage_date DESC LIMIT 1
            """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, customerId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractUsageFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.out.println("Error getting latest usage: " + e.getMessage());
        }
        return null;
    }

    // New methods for Reports
    public List<ElectricityUsage> getAllBillingRecords() {
        List<ElectricityUsage> billingRecords = new ArrayList<>();
        String sql = """
            SELECT u.*, c.name as customer_name 
            FROM electricity_usage u 
            LEFT JOIN customers c ON u.customer_id = c.customer_id 
            ORDER BY u.usage_date DESC
            """;

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                ElectricityUsage usage = extractUsageFromResultSet(rs);
                billingRecords.add(usage);
            }
        } catch (SQLException e) {
            System.out.println("Error getting billing records: " + e.getMessage());
        }
        return billingRecords;
    }

    public boolean addBillingRecord(ElectricityUsage usage) {
        String sql = "INSERT INTO electricity_usage (customer_id, usage_date, kwh_used, bill_amount, status) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, usage.getCustomerId());
            pstmt.setString(2, usage.getUsageDate());
            pstmt.setDouble(3, usage.getKwhUsed());
            pstmt.setDouble(4, usage.getBillAmount());
            pstmt.setString(5, usage.getStatus());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error adding billing record: " + e.getMessage());
            return false;
        }
    }

    public boolean updateBillingRecord(ElectricityUsage usage) {
        String sql = "UPDATE electricity_usage SET customer_id = ?, usage_date = ?, kwh_used = ?, bill_amount = ?, status = ? WHERE usage_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, usage.getCustomerId());
            pstmt.setString(2, usage.getUsageDate());
            pstmt.setDouble(3, usage.getKwhUsed());
            pstmt.setDouble(4, usage.getBillAmount());
            pstmt.setString(5, usage.getStatus());
            pstmt.setInt(6, usage.getUsageId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error updating billing record: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteBillingRecord(int usageId) {
        String sql = "DELETE FROM electricity_usage WHERE usage_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, usageId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error deleting billing record: " + e.getMessage());
            return false;
        }
    }

    public List<ElectricityUsage> searchBillingRecords(String searchTerm) {
        List<ElectricityUsage> searchResults = new ArrayList<>();
        String sql = """
            SELECT u.*, c.name as customer_name 
            FROM electricity_usage u 
            LEFT JOIN customers c ON u.customer_id = c.customer_id 
            WHERE u.customer_id LIKE ? OR c.name LIKE ?
            ORDER BY u.usage_date DESC
            """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, "%" + searchTerm + "%");
            pstmt.setString(2, "%" + searchTerm + "%");

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                ElectricityUsage usage = extractUsageFromResultSet(rs);
                searchResults.add(usage);
            }
        } catch (SQLException e) {
            System.out.println("Error searching billing records: " + e.getMessage());
        }
        return searchResults;
    }

    public double getTotalRevenue() {
        String sql = "SELECT SUM(bill_amount) as total FROM electricity_usage WHERE status = 'Paid'";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getDouble("total");
            }
        } catch (SQLException e) {
            System.out.println("Error getting total revenue: " + e.getMessage());
        }
        return 0.0;
    }

    public List<ElectricityUsage> getBillsByStatus(String status) {
        List<ElectricityUsage> bills = new ArrayList<>();
        String sql = """
            SELECT u.*, c.name as customer_name 
            FROM electricity_usage u 
            LEFT JOIN customers c ON u.customer_id = c.customer_id 
            WHERE u.status = ?
            ORDER BY u.usage_date DESC
            """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                ElectricityUsage usage = extractUsageFromResultSet(rs);
                bills.add(usage);
            }
        } catch (SQLException e) {
            System.out.println("Error getting bills by status: " + e.getMessage());
        }
        return bills;
    }

    public List<ElectricityUsage> getBillingRecordsByDateRange(String startDate, String endDate) {
        List<ElectricityUsage> billingRecords = new ArrayList<>();
        String sql = """
            SELECT u.*, c.name as customer_name 
            FROM electricity_usage u 
            LEFT JOIN customers c ON u.customer_id = c.customer_id 
            WHERE u.usage_date BETWEEN ? AND ?
            ORDER BY u.usage_date DESC
            """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, startDate);
            pstmt.setString(2, endDate);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                ElectricityUsage usage = extractUsageFromResultSet(rs);
                billingRecords.add(usage);
            }
        } catch (SQLException e) {
            System.out.println("Error getting billing records by date range: " + e.getMessage());
        }
        return billingRecords;
    }

    public boolean updateBillStatus(int usageId, String status) {
        String sql = "UPDATE electricity_usage SET status = ? WHERE usage_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, usageId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error updating bill status: " + e.getMessage());
            return false;
        }
    }


    private ElectricityUsage extractUsageFromResultSet(ResultSet rs) throws SQLException {
        ElectricityUsage usage = new ElectricityUsage();
        usage.setUsageId(rs.getInt("usage_id"));
        usage.setCustomerId(rs.getString("customer_id"));
        usage.setCustomerName(rs.getString("customer_name"));
        usage.setUsageDate(rs.getString("usage_date"));
        usage.setKwhUsed(rs.getDouble("kwh_used"));
        usage.setBillAmount(rs.getDouble("bill_amount"));
        usage.setStatus(rs.getString("status"));


        double kwhUsed = usage.getKwhUsed();
        double billAmount = usage.getBillAmount();
        double rate = (kwhUsed > 0) ? billAmount / kwhUsed : 0.0;
        usage.setRate(rate);

        return usage;
    }
}