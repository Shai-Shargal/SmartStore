package com.smartstore.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL = System.getenv().getOrDefault(
        "DB_URL", "jdbc:postgresql://localhost:5432/smartstore");
    private static final String USER = System.getenv().getOrDefault(
        "DB_USER", "postgres");
    private static final String PASSWORD = System.getenv().getOrDefault(
        "DB_PASSWORD", "");

    private static Connection instance;

    private DatabaseConnection() {}

    public static Connection getInstance() throws SQLException {
        if (instance == null || instance.isClosed()) {
            instance = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return instance;
    }

    public static void close() throws SQLException {
        if (instance != null && !instance.isClosed()) {
            instance.close();
        }
    }
}
