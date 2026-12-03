package com.curugpanjang.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL = System.getenv().getOrDefault(
            "CURUG_DB_URL", "jdbc:postgresql://localhost:5432/db_curug_panjang");
    private static final String USER = System.getenv().getOrDefault(
            "CURUG_DB_USER", "postgres");
    private static final String PASSWORD = System.getenv().getOrDefault(
            "CURUG_DB_PASSWORD", "prawira28");

    private static String lastError = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            boolean ok = conn != null && !conn.isClosed();
            lastError = "";
            return ok;
        } catch (SQLException e) {
            lastError = e.getMessage();
            return false;
        }
    }

    public static String getLastError() {
        return lastError;
    }

    public static String getUrl() {
        return URL;
    }
}
