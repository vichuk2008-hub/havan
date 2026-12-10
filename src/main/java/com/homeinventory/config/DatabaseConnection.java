package com.homeinventory.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/home_inventory?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&connectTimeout=5000&socketTimeout=10000";

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        String url = setting("DB_URL", DEFAULT_URL);
        String user = requiredSetting("DB_USER");
        String password = requiredSetting("DB_PASSWORD");
        return DriverManager.getConnection(url, user, password);
    }

    private static String requiredSetting(String name) throws SQLException {
        String value = setting(name, null);
        if (value == null || value.isBlank()) {
            throw new SQLException("Required database setting " + name + " is missing.");
        }
        return value;
    }

    private static String setting(String name, String fallback) {
        String value = System.getProperty(name);
        if (value == null || value.isBlank()) {
            value = System.getenv(name);
        }
        return value == null || value.isBlank() ? fallback : value;
    }
}
