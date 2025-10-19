package com.example.slivia;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    private static final String URL = "jdbc:sqlite:lec_billing.db";

    public static Connection connect() {
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(URL);
            System.out.println("Connection to SQLite has been established.");
        } catch (SQLException e) {
            System.out.println("Connection failed: " + e.getMessage());
        }
        return conn;
    }

    public static void initializeDatabase() {
        String createCustomersTable = """
            CREATE TABLE IF NOT EXISTS customers (
                customer_id VARCHAR(20) PRIMARY KEY,
                name VARCHAR(100) NOT NULL,
                address TEXT,
                meter_number VARCHAR(50) UNIQUE,
                registration_date TEXT
            );
            """;

        String createUsageTable = """
            CREATE TABLE IF NOT EXISTS electricity_usage (
                usage_id INTEGER PRIMARY KEY AUTOINCREMENT,
                customer_id VARCHAR(20),
                usage_date TEXT,
                kwh_used DECIMAL(10,2),
                bill_amount DECIMAL(10,2),
                status VARCHAR(20) DEFAULT 'Pending',
                FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
            );
            """;

        String createUsersTable = """
            CREATE TABLE IF NOT EXISTS users (
                user_id INTEGER PRIMARY KEY AUTOINCREMENT,
                username VARCHAR(50) UNIQUE,
                password VARCHAR(100),
                role VARCHAR(20) DEFAULT 'staff'
            );
            """;

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createCustomersTable);
            stmt.execute(createUsageTable);
            stmt.execute(createUsersTable);


            try {
                stmt.execute("ALTER TABLE electricity_usage ADD COLUMN status VARCHAR(20) DEFAULT 'Pending'");
            } catch (SQLException e) {

                System.out.println("Status column might already exist: " + e.getMessage());
            }

            String insertAdmin = """
                INSERT OR IGNORE INTO users (username, password, role) 
                VALUES ('livy', 'qwerty', 'admin')
                """;
            stmt.execute(insertAdmin);

            System.out.println("Database initialized successfully.");
        } catch (SQLException e) {
            System.out.println("Database initialization failed: " + e.getMessage());
        }
    }


    public static void updateDatabaseSchema() {
        String addStatusColumn = "ALTER TABLE electricity_usage ADD COLUMN status VARCHAR(20) DEFAULT 'Pending'";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(addStatusColumn);
            System.out.println("Database schema updated successfully.");
        } catch (SQLException e) {
            System.out.println("Schema update failed (column might already exist): " + e.getMessage());
        }
    }
}