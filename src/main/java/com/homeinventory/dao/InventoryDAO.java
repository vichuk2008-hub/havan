package com.homeinventory.dao;

import com.homeinventory.config.DatabaseConnection;
import com.homeinventory.model.InventoryItem;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class InventoryDAO {
    private static final String SELECT_COLUMNS = "SELECT i.*, c.name AS category_name FROM inventory_items i " +
            "JOIN categories c ON c.id = i.category_id AND c.user_id = i.user_id ";

    public List<InventoryItem> getAll(long userId, String search, long categoryId, String sort) throws SQLException {
        String orderBy = switch (sort == null ? "" : sort) {
            case "price_asc" -> "i.purchase_price ASC, i.name ASC";
            case "price_desc" -> "i.purchase_price DESC, i.name ASC";
            case "quantity_asc" -> "i.quantity ASC, i.name ASC";
            case "quantity_desc" -> "i.quantity DESC, i.name ASC";
            case "date_asc" -> "i.purchase_date ASC, i.name ASC";
            case "date_desc" -> "i.purchase_date DESC, i.name ASC";
            default -> "i.created_at DESC";
        };
        String sql = SELECT_COLUMNS + "WHERE i.user_id = ? AND (? = '' OR i.name LIKE ?) " +
                "AND (? = 0 OR i.category_id = ?) ORDER BY " + orderBy;
        List<InventoryItem> items = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            String query = search == null ? "" : search.trim();
            statement.setLong(1, userId);
            statement.setString(2, query);
            statement.setString(3, "%" + query + "%");
            statement.setLong(4, categoryId);
            statement.setLong(5, categoryId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) items.add(map(result));
            }
        }
        return items;
    }

    public InventoryItem getById(long userId, long itemId) throws SQLException {
        String sql = SELECT_COLUMNS + "WHERE i.user_id = ? AND i.id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            statement.setLong(2, itemId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? map(result) : null;
            }
        }
    }

    public long insert(InventoryItem item) throws SQLException {
        String sql = "INSERT INTO inventory_items (user_id, category_id, name, quantity, purchase_price, purchase_date, " +
                "expiry_date, warranty_expiry, brand, location, description, image_url) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                bind(statement, item, 1);
                statement.executeUpdate();
                long itemId;
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (!keys.next()) throw new SQLException("Creating item did not return an ID.");
                    itemId = keys.getLong(1);
                }
                recordStock(connection, item.getUserId(), itemId, 0, item.getQuantity(), "Initial stock");
                connection.commit();
                return itemId;
            } catch (SQLException exception) {
                rollback(connection, exception);
                throw exception;
            }
        }
    }

    public boolean update(InventoryItem item) throws SQLException {
        String sql = "UPDATE inventory_items SET category_id = ?, name = ?, quantity = ?, purchase_price = ?, " +
                "purchase_date = ?, expiry_date = ?, warranty_expiry = ?, brand = ?, location = ?, description = ?, image_url = ? " +
                "WHERE id = ? AND user_id = ? AND EXISTS (SELECT 1 FROM categories c WHERE c.id = ? AND c.user_id = ?)";
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int previous = currentQuantity(connection, item.getUserId(), item.getId());
                if (previous < 0) {
                    connection.rollback();
                    return false;
                }
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setLong(1, item.getCategoryId());
                    statement.setString(2, item.getName());
                    statement.setInt(3, item.getQuantity());
                    statement.setBigDecimal(4, item.getPurchasePrice());
                    setDate(statement, 5, item.getPurchaseDate());
                    setDate(statement, 6, item.getExpiryDate());
                    setDate(statement, 7, item.getWarrantyExpiry());
                    statement.setString(8, item.getBrand());
                    statement.setString(9, item.getLocation());
                    statement.setString(10, item.getDescription());
                    statement.setString(11, item.getImageUrl());
                    statement.setLong(12, item.getId());
                    statement.setLong(13, item.getUserId());
                    statement.setLong(14, item.getCategoryId());
                    statement.setLong(15, item.getUserId());
                    if (statement.executeUpdate() == 0) {
                        connection.rollback();
                        return false;
                    }
                }
                if (previous != item.getQuantity()) {
                    recordStock(connection, item.getUserId(), item.getId(), previous, item.getQuantity(), "Item edited");
                }
                connection.commit();
                return true;
            } catch (SQLException exception) {
                rollback(connection, exception);
                throw exception;
            }
        }
    }

    public boolean updateStock(long userId, long itemId, int quantity) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int previous = currentQuantity(connection, userId, itemId);
                if (previous < 0) {
                    connection.rollback();
                    return false;
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE inventory_items SET quantity = ? WHERE id = ? AND user_id = ?")) {
                    statement.setInt(1, quantity);
                    statement.setLong(2, itemId);
                    statement.setLong(3, userId);
                    statement.executeUpdate();
                }
                recordStock(connection, userId, itemId, previous, quantity, "Stock updated");
                connection.commit();
                return true;
            } catch (SQLException exception) {
                rollback(connection, exception);
                throw exception;
            }
        }
    }

    public boolean delete(long userId, long itemId) throws SQLException {
        String sql = "DELETE FROM inventory_items WHERE id = ? AND user_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, itemId);
            statement.setLong(2, userId);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean hasDuplicate(long userId, String name, long excludingId) throws SQLException {
        String sql = "SELECT 1 FROM inventory_items WHERE user_id = ? AND LOWER(name) = LOWER(?) AND id <> ? LIMIT 1";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            statement.setString(2, name);
            statement.setLong(3, excludingId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private static int currentQuantity(Connection connection, long userId, long itemId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT quantity FROM inventory_items WHERE user_id = ? AND id = ? FOR UPDATE")) {
            statement.setLong(1, userId);
            statement.setLong(2, itemId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getInt(1) : -1;
            }
        }
    }

    private static void rollback(Connection connection, SQLException cause) {
        try {
            connection.rollback();
        } catch (SQLException rollbackException) {
            cause.addSuppressed(rollbackException);
        }
    }

    private static void recordStock(Connection connection, long userId, long itemId,
                                    int previous, int current, String reason) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO stock_history (user_id, item_id, previous_quantity, new_quantity, change_reason) VALUES (?, ?, ?, ?, ?)")) {
            statement.setLong(1, userId);
            statement.setLong(2, itemId);
            statement.setInt(3, previous);
            statement.setInt(4, current);
            statement.setString(5, reason);
            statement.executeUpdate();
        }
    }

    private static void bind(PreparedStatement statement, InventoryItem item, int start) throws SQLException {
        statement.setLong(start, item.getUserId());
        statement.setLong(start + 1, item.getCategoryId());
        statement.setString(start + 2, item.getName());
        statement.setInt(start + 3, item.getQuantity());
        statement.setBigDecimal(start + 4, item.getPurchasePrice());
        setDate(statement, start + 5, item.getPurchaseDate());
        setDate(statement, start + 6, item.getExpiryDate());
        setDate(statement, start + 7, item.getWarrantyExpiry());
        statement.setString(start + 8, item.getBrand());
        statement.setString(start + 9, item.getLocation());
        statement.setString(start + 10, item.getDescription());
        statement.setString(start + 11, item.getImageUrl());
    }

    private static void setDate(PreparedStatement statement, int index, java.time.LocalDate value) throws SQLException {
        if (value == null) statement.setNull(index, java.sql.Types.DATE);
        else statement.setDate(index, Date.valueOf(value));
    }

    private static InventoryItem map(ResultSet result) throws SQLException {
        InventoryItem item = new InventoryItem();
        item.setId(result.getLong("id"));
        item.setUserId(result.getLong("user_id"));
        item.setCategoryId(result.getLong("category_id"));
        item.setCategoryName(result.getString("category_name"));
        item.setName(result.getString("name"));
        item.setQuantity(result.getInt("quantity"));
        item.setPurchasePrice(result.getBigDecimal("purchase_price"));
        Date purchaseDate = result.getDate("purchase_date");
        Date expiryDate = result.getDate("expiry_date");
        Date warrantyExpiry = result.getDate("warranty_expiry");
        item.setPurchaseDate(purchaseDate == null ? null : purchaseDate.toLocalDate());
        item.setExpiryDate(expiryDate == null ? null : expiryDate.toLocalDate());
        item.setWarrantyExpiry(warrantyExpiry == null ? null : warrantyExpiry.toLocalDate());
        item.setBrand(result.getString("brand"));
        item.setLocation(result.getString("location"));
        item.setDescription(result.getString("description"));
        item.setImageUrl(result.getString("image_url"));
        return item;
    }
}
