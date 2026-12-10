package com.homeinventory.dao;

import com.homeinventory.config.DatabaseConnection;
import com.homeinventory.model.Notification;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {
    public void addDuplicateWarning(long userId, long itemId, String name) throws SQLException {
        String sql = "INSERT INTO notifications (user_id, item_id, type, message) VALUES (?, ?, 'DUPLICATE', ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            statement.setLong(2, itemId);
            statement.setString(3, "Possible duplicate: another item is named \"" + name + "\".");
            statement.executeUpdate();
        }
    }

    public List<Notification> getAll(long userId) throws SQLException {
        List<Notification> notifications = new ArrayList<>();
        String sql = "SELECT id, type, message, is_read, created_at FROM notifications WHERE user_id = ? ORDER BY is_read, created_at DESC LIMIT 50";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    notifications.add(new Notification(result.getLong("id"), result.getString("type"),
                            result.getString("message"), result.getBoolean("is_read"),
                            result.getTimestamp("created_at").toLocalDateTime()));
                }
            }
        }
        return notifications;
    }

    public int countUnread(long userId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT COUNT(*) FROM notifications WHERE user_id = ? AND is_read = FALSE")) {
            statement.setLong(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getInt(1);
            }
        }
    }

    public void ensureInventoryAlerts(long userId) throws SQLException {
        String lowStock = "INSERT INTO notifications (user_id, item_id, type, message) " +
                "SELECT i.user_id, i.id, 'LOW_STOCK', CONCAT(i.name, ' is running low (', i.quantity, ' remaining).') " +
                "FROM inventory_items i WHERE i.user_id = ? AND i.quantity <= 2 AND NOT EXISTS " +
                "(SELECT 1 FROM notifications n WHERE n.user_id = i.user_id AND n.item_id = i.id AND n.type = 'LOW_STOCK' " +
                "AND n.created_at >= DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 7 DAY))";
        String expiry = "INSERT INTO notifications (user_id, item_id, type, message) " +
                "SELECT i.user_id, i.id, 'EXPIRY', CONCAT(i.name, ' expires on ', DATE_FORMAT(i.expiry_date, '%b %e, %Y'), '.') " +
                "FROM inventory_items i WHERE i.user_id = ? AND i.expiry_date BETWEEN CURRENT_DATE AND DATE_ADD(CURRENT_DATE, INTERVAL 30 DAY) " +
                "AND NOT EXISTS (SELECT 1 FROM notifications n WHERE n.user_id = i.user_id AND n.item_id = i.id AND n.type = 'EXPIRY' " +
                "AND n.created_at >= DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 7 DAY))";
        String warranty = "INSERT INTO notifications (user_id, item_id, type, message) " +
                "SELECT i.user_id, i.id, 'WARRANTY', CONCAT(i.name, ' warranty expires on ', DATE_FORMAT(i.warranty_expiry, '%b %e, %Y'), '.') " +
                "FROM inventory_items i WHERE i.user_id = ? AND i.warranty_expiry BETWEEN CURRENT_DATE AND DATE_ADD(CURRENT_DATE, INTERVAL 30 DAY) " +
                "AND NOT EXISTS (SELECT 1 FROM notifications n WHERE n.user_id = i.user_id AND n.item_id = i.id AND n.type = 'WARRANTY' " +
                "AND n.created_at >= DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 7 DAY))";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement lowStatement = connection.prepareStatement(lowStock);
             PreparedStatement expiryStatement = connection.prepareStatement(expiry);
             PreparedStatement warrantyStatement = connection.prepareStatement(warranty)) {
            lowStatement.setLong(1, userId);
            expiryStatement.setLong(1, userId);
            warrantyStatement.setLong(1, userId);
            lowStatement.executeUpdate();
            expiryStatement.executeUpdate();
            warrantyStatement.executeUpdate();
        }
    }

    public void markAllRead(long userId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE notifications SET is_read = TRUE WHERE user_id = ?")) {
            statement.setLong(1, userId);
            statement.executeUpdate();
        }
    }
}
