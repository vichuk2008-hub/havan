package com.homeinventory.dao;

import com.homeinventory.config.DatabaseConnection;
import com.homeinventory.model.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {
    public List<Category> getAll(long userId) throws SQLException {
        String sql = "SELECT c.id, c.name, COUNT(i.id) AS item_count FROM categories c " +
                "LEFT JOIN inventory_items i ON i.category_id = c.id AND i.user_id = c.user_id " +
                "WHERE c.user_id = ? GROUP BY c.id, c.name ORDER BY c.name";
        List<Category> categories = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    categories.add(new Category(result.getLong("id"), result.getString("name"), result.getInt("item_count")));
                }
            }
        }
        return categories;
    }

    public long insert(long userId, String name) throws SQLException {
        String sql = "INSERT INTO categories (user_id, name) VALUES (?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, userId);
            statement.setString(2, name);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Creating category did not return an ID.");
                return keys.getLong(1);
            }
        }
    }

    public void insertDefaults(Connection connection, long userId) throws SQLException {
        String sql = "INSERT INTO categories (user_id, name) VALUES (?, ?)";
        String[] defaults = {"Electronics", "Furniture", "Kitchen Appliances", "Groceries",
                "Clothing", "Medicines", "Cleaning Supplies", "Other"};
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (String name : defaults) {
                statement.setLong(1, userId);
                statement.setString(2, name);
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    public boolean belongsToUser(long categoryId, long userId) throws SQLException {
        String sql = "SELECT 1 FROM categories WHERE id = ? AND user_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, categoryId);
            statement.setLong(2, userId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }
}
