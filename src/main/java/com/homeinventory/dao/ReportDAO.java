package com.homeinventory.dao;

import com.homeinventory.config.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReportDAO {
    public Map<String, Object> getOverview(long userId) throws SQLException {
        String sql = "SELECT (SELECT COUNT(*) FROM inventory_items WHERE user_id = ?) AS total_items, " +
                "(SELECT COUNT(*) FROM categories WHERE user_id = ?) AS total_categories, " +
                "(SELECT COALESCE(SUM(quantity * purchase_price), 0) FROM inventory_items WHERE user_id = ?) AS total_value, " +
                "(SELECT COUNT(*) FROM inventory_items WHERE user_id = ? AND quantity <= 2) AS low_stock, " +
                "(SELECT COUNT(*) FROM inventory_items WHERE user_id = ? AND expiry_date < CURRENT_DATE) AS expired_items";
        Map<String, Object> overview = new LinkedHashMap<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 1; i <= 5; i++) statement.setLong(i, userId);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                overview.put("totalItems", result.getInt("total_items"));
                overview.put("totalCategories", result.getInt("total_categories"));
                overview.put("totalValue", result.getBigDecimal("total_value"));
                overview.put("lowStock", result.getInt("low_stock"));
                overview.put("expiredItems", result.getInt("expired_items"));
            }
        }
        return overview;
    }

    public List<Map<String, Object>> getCategoryTotals(long userId) throws SQLException {
        String sql = "SELECT c.name, COALESCE(SUM(i.quantity * i.purchase_price), 0) AS total_value, COUNT(i.id) AS item_count " +
                "FROM categories c LEFT JOIN inventory_items i ON i.category_id = c.id AND i.user_id = c.user_id " +
                "WHERE c.user_id = ? GROUP BY c.id, c.name ORDER BY total_value DESC";
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("name", result.getString("name"));
                    row.put("value", result.getBigDecimal("total_value"));
                    row.put("count", result.getInt("item_count"));
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    public List<Map<String, Object>> getMonthlyPurchases(long userId) throws SQLException {
        String sql = "SELECT DATE_FORMAT(purchase_date, '%b %Y') AS month_label, " +
                "DATE_FORMAT(purchase_date, '%Y-%m') AS month_key, SUM(quantity * purchase_price) AS total_value " +
                "FROM inventory_items WHERE user_id = ? AND purchase_date >= DATE_SUB(CURRENT_DATE, INTERVAL 5 MONTH) " +
                "GROUP BY month_key, month_label ORDER BY month_key";
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("month", result.getString("month_label"));
                    row.put("value", result.getBigDecimal("total_value"));
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    public List<Map<String, Object>> getRecentItems(long userId, int limit) throws SQLException {
        String sql = "SELECT i.name, i.quantity, i.purchase_price, c.name AS category_name, i.created_at " +
                "FROM inventory_items i JOIN categories c ON c.id = i.category_id AND c.user_id = i.user_id " +
                "WHERE i.user_id = ? ORDER BY i.created_at DESC LIMIT ?";
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            statement.setInt(2, limit);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("name", result.getString("name"));
                    row.put("quantity", result.getInt("quantity"));
                    row.put("price", result.getBigDecimal("purchase_price"));
                    row.put("category", result.getString("category_name"));
                    row.put("date", result.getTimestamp("created_at").toLocalDateTime().toLocalDate());
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    public List<Map<String, Object>> getMonthlyReport(long userId) throws SQLException {
        String sql = "SELECT DATE_FORMAT(purchase_date, '%b %Y') AS month_label, COUNT(*) AS items, " +
                "COALESCE(SUM(quantity * purchase_price), 0) AS total_value FROM inventory_items " +
                "WHERE user_id = ? AND purchase_date IS NOT NULL GROUP BY YEAR(purchase_date), MONTH(purchase_date), month_label " +
                "ORDER BY YEAR(purchase_date) DESC, MONTH(purchase_date) DESC LIMIT 12";
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("month", result.getString("month_label"));
                    row.put("count", result.getInt("items"));
                    BigDecimal value = result.getBigDecimal("total_value");
                    row.put("value", value);
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    public List<Map<String, Object>> getLowStock(long userId) throws SQLException {
        String sql = "SELECT i.name, i.quantity, i.location, c.name AS category_name FROM inventory_items i " +
                "JOIN categories c ON c.id = i.category_id AND c.user_id = i.user_id " +
                "WHERE i.user_id = ? AND i.quantity <= 2 ORDER BY i.quantity, i.name";
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("name", result.getString("name"));
                    row.put("quantity", result.getInt("quantity"));
                    row.put("location", result.getString("location"));
                    row.put("category", result.getString("category_name"));
                    rows.add(row);
                }
            }
        }
        return rows;
    }
}
