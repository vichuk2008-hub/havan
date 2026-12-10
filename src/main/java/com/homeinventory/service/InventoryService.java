package com.homeinventory.service;

import com.homeinventory.dao.CategoryDAO;
import com.homeinventory.dao.InventoryDAO;
import com.homeinventory.model.InventoryItem;

import java.math.BigDecimal;
import java.net.URI;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class InventoryService {
    private final InventoryDAO inventoryDAO = new InventoryDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    public long create(long userId, InventoryItem item) throws SQLException {
        validate(userId, item);
        return inventoryDAO.insert(item);
    }

    public boolean update(long userId, InventoryItem item) throws SQLException {
        item.setUserId(userId);
        validate(userId, item);
        return inventoryDAO.update(item);
    }

    public static InventoryItem fromForm(long userId, String id, String categoryId, String name,
                                         String quantity, String price, String purchaseDate, String expiryDate,
                                         String warrantyExpiry, String brand, String location, String description,
                                         String imageUrl) {
        try {
            InventoryItem item = new InventoryItem();
            item.setUserId(userId);
            item.setId(blank(id) ? 0 : Long.parseLong(id));
            item.setCategoryId(Long.parseLong(categoryId));
            item.setName(name == null ? "" : name.trim());
            item.setQuantity(Integer.parseInt(quantity));
            item.setPurchasePrice(new BigDecimal(price));
            item.setPurchaseDate(parseDate(purchaseDate));
            item.setExpiryDate(parseDate(expiryDate));
            item.setWarrantyExpiry(parseDate(warrantyExpiry));
            item.setBrand(trimOrNull(brand));
            item.setLocation(trimOrNull(location));
            item.setDescription(trimOrNull(description));
            item.setImageUrl(trimOrNull(imageUrl));
            return item;
        } catch (NumberFormatException | DateTimeParseException exception) {
            throw new IllegalArgumentException("Check the category, quantity, price, and date fields.");
        }
    }

    private void validate(long userId, InventoryItem item) throws SQLException {
        if (item.getName() == null || item.getName().isBlank() || item.getName().length() > 160) {
            throw new IllegalArgumentException("Item name is required and must be 160 characters or fewer.");
        }
        if (item.getQuantity() < 0 || item.getQuantity() > 1_000_000) {
            throw new IllegalArgumentException("Quantity must be between 0 and 1,000,000.");
        }
        if (item.getPurchasePrice() == null || item.getPurchasePrice().signum() < 0
                || item.getPurchasePrice().scale() > 2 || item.getPurchasePrice().precision() > 12) {
            throw new IllegalArgumentException("Price must be a non-negative amount with up to 2 decimal places.");
        }
        if (item.getDescription() != null && item.getDescription().length() > 2000) {
            throw new IllegalArgumentException("Description must be 2,000 characters or fewer.");
        }
        if (!categoryDAO.belongsToUser(item.getCategoryId(), userId)) {
            throw new IllegalArgumentException("Select one of your available categories.");
        }
        if (item.getImageUrl() != null) {
            try {
                URI uri = URI.create(item.getImageUrl());
                if (!("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))
                        || uri.getHost() == null || item.getImageUrl().length() > 1000) {
                    throw new IllegalArgumentException("Image URL must be a valid http or https address.");
                }
            } catch (IllegalArgumentException exception) {
                throw new IllegalArgumentException("Image URL must be a valid http or https address.");
            }
        }
        if (item.getBrand() != null && item.getBrand().length() > 100) throw new IllegalArgumentException("Brand must be 100 characters or fewer.");
        if (item.getLocation() != null && item.getLocation().length() > 100) throw new IllegalArgumentException("Location must be 100 characters or fewer.");
    }

    private static LocalDate parseDate(String value) {
        return blank(value) ? null : LocalDate.parse(value);
    }
    private static boolean blank(String value) { return value == null || value.isBlank(); }
    private static String trimOrNull(String value) { return blank(value) ? null : value.trim(); }
}
