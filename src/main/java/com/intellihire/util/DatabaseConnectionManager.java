package com.intellihire.util;

import com.intellihire.config.DatabaseConfig;
import com.intellihire.exception.DatabaseException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Centralized JDBC Connection Manager ensuring parameterized queries,
 * connection pooling semantics, and transaction safety.
 */
public class DatabaseConnectionManager {

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new DatabaseException("MySQL JDBC Driver not found in classpath.", e);
        }
    }

    /**
     * Obtains a new active JDBC connection to MySQL.
     * Callers should use try-with-resources.
     */
    public static Connection getConnection() throws SQLException {
        String url = DatabaseConfig.getJdbcUrl();
        String user = DatabaseConfig.getUsername();
        String password = DatabaseConfig.getPassword();
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Validates connection health.
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn.isValid(3);
        } catch (Exception e) {
            System.err.println("[DatabaseConnectionManager] Connection test failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Safely rolls back an ongoing transaction.
     */
    public static void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException e) {
                System.err.println("[DatabaseConnectionManager] Failed to rollback transaction: " + e.getMessage());
            }
        }
    }

    /**
     * Safely restores auto-commit status.
     */
    public static void resetAutoCommitQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                System.err.println("[DatabaseConnectionManager] Failed to reset auto-commit: " + e.getMessage());
            }
        }
    }
}
