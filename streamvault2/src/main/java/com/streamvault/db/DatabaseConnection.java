package com.streamvault.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DatabaseConnection — single-responsibility utility that opens and closes
 * JDBC connections to the streamvault MySQL database.
 *
 * Set the STREAMVAULT_DB_USER and STREAMVAULT_DB_PASSWORD environment variables
 * to your local MySQL credentials.
 */
public class DatabaseConnection {

    // ── Set STREAMVAULT_DB_USER / STREAMVAULT_DB_PASSWORD for your MySQL ──
    //    DB name is "streamvault" — matches the streamvault_database.sql file
    private static final String DB_URL      = "jdbc:mysql://localhost:3306/streamvault"
                                            + "?useSSL=false"
                                            + "&serverTimezone=UTC"
                                            + "&allowPublicKeyRetrieval=true"
                                            + "&characterEncoding=UTF-8";
    // Read from environment variables so no password is stored in the code.
    private static final String DB_USER     = envOr("STREAMVAULT_DB_USER", "root");
    private static final String DB_PASSWORD = envOr("STREAMVAULT_DB_PASSWORD", "");

    private static String envOr(String name, String fallback) {
        String v = System.getenv(name);
        return (v == null || v.isEmpty()) ? fallback : v;
    }
    // ───────────────────────────────────────────────────────────────────────

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC Driver not found. Add mysql-connector-j to pom.xml", e);
        }
    }

    /**
     * Opens a fresh connection to the streamvault database.
     * Use inside try-with-resources so it closes automatically.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    /** Convenience close — safe to call with null. */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try { conn.close(); } catch (SQLException ignored) {}
        }
    }
}
