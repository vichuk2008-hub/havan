package com.homeinventory.integration;

import com.homeinventory.config.DatabaseConnection;
import com.homeinventory.dao.CategoryDAO;
import com.homeinventory.dao.InventoryDAO;
import com.homeinventory.dao.NotificationDAO;
import com.homeinventory.dao.ReportDAO;
import com.homeinventory.dao.UserDAO;
import com.homeinventory.model.Category;
import com.homeinventory.model.InventoryItem;
import com.homeinventory.model.User;
import com.homeinventory.service.AuthService;
import com.homeinventory.service.InventoryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MySqlIntegrationTest {
    @Test
    @EnabledIfEnvironmentVariable(named = "RUN_MYSQL_INTEGRATION_TESTS", matches = "true")
    void registrationAuthenticationTenantIsolationAndInventoryCrud() throws Exception {
        String oldUrl = System.getProperty("DB_URL");
        String oldUser = System.getProperty("DB_USER");
        String oldPassword = System.getProperty("DB_PASSWORD");
        String testUrl = configuredValue("TEST_DB_URL", "DB_URL", System.getenv(), System.getProperties());
        String testUser = requiredSetting("TEST_DB_USER", "DB_USER");
        String testPassword = requiredSetting("TEST_DB_PASSWORD", "DB_PASSWORD");
        if (testUrl != null) System.setProperty("DB_URL", testUrl);
        System.setProperty("DB_USER", testUser);
        System.setProperty("DB_PASSWORD", testPassword);

        String suffix = UUID.randomUUID().toString().replace("-", "");
        String firstEmail = "integration-" + suffix + "@example.test";
        String secondEmail = "integration-other-" + suffix + "@example.test";
        AuthService auth = new AuthService();
        User firstUser = null;
        User secondUser = null;
        Throwable testFailure = null;
        try {
            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement("SELECT VERSION()")) {
                try (ResultSet result = statement.executeQuery()) {
                    assertTrue(result.next());
                    assertTrue(result.getString(1).startsWith("8."), "Integration tests require MySQL 8.");
                }
            }

            auth.register("Integration Tester", firstEmail, "HomeInventory!2026");
            firstUser = new UserDAO().findByEmail(firstEmail);
            assertNotNull(firstUser);
            assertEquals(firstUser.getId(), auth.login(firstEmail, "HomeInventory!2026").getId());
            auth.register("Second Tester", secondEmail, "OtherPassword!2026");
            secondUser = new UserDAO().findByEmail(secondEmail);
            assertNotNull(secondUser);
            assertEquals(secondUser.getId(), auth.login(secondEmail, "OtherPassword!2026").getId());
            assertNotNull(firstUser);
            assertNotNull(secondUser);
            assertNull(auth.login(firstEmail, "wrong-password"));
            assertThrows(IllegalArgumentException.class,
                    () -> auth.register("Duplicate", firstEmail, "HomeInventory!2026"));

            CategoryDAO categoryDAO = new CategoryDAO();
            List<Category> firstCategories = categoryDAO.getAll(firstUser.getId());
            List<Category> secondCategories = categoryDAO.getAll(secondUser.getId());
            assertEquals(8, firstCategories.size());
            assertEquals(8, secondCategories.size());
            long firstUserId = firstUser.getId();
            executeSampleData(firstEmail);

            InventoryService inventoryService = new InventoryService();
            InventoryDAO inventoryDAO = new InventoryDAO();
            assertEquals(3, inventoryDAO.getAll(firstUser.getId(), "", 0, "").size(),
                    "The checked-in sample data script should add its three records.");
            InventoryItem firstItem = item(firstUser.getId(), firstCategories.get(0));
            InventoryItem invalidCategoryItem = item(firstUser.getId(), secondCategories.get(0));
            assertThrows(IllegalArgumentException.class,
                    () -> inventoryService.create(firstUserId, invalidCategoryItem));
            long firstItemId = inventoryService.create(firstUser.getId(), firstItem);
            InventoryItem secondItem = item(secondUser.getId(), secondCategories.get(0));
            secondItem.setName(firstItem.getName());
            long secondItemId = inventoryService.create(secondUser.getId(), secondItem);

            assertNotNull(inventoryDAO.getById(firstUser.getId(), firstItemId));
            assertNull(inventoryDAO.getById(secondUser.getId(), firstItemId));
            assertEquals(4, inventoryDAO.getAll(firstUser.getId(), "", 0, "date_desc").size());
            assertEquals(1, inventoryDAO.getAll(secondUser.getId(), "", 0, "date_desc").size());
            assertEquals(1, inventoryDAO.getAll(firstUser.getId(), firstItem.getName(),
                    firstItem.getCategoryId(), "price_asc").size());
            assertFalse(inventoryDAO.hasDuplicate(firstUser.getId(), firstItem.getName(), 0),
                    "Another account's item must not trigger a duplicate warning.");
            assertFalse(inventoryDAO.updateStock(secondUser.getId(), firstItemId, 0));
            assertFalse(inventoryDAO.delete(secondUser.getId(), firstItemId));
            InventoryItem unauthorizedEdit = item(secondUser.getId(), secondCategories.get(0));
            unauthorizedEdit.setId(firstItemId);
            assertFalse(inventoryService.update(secondUser.getId(), unauthorizedEdit));

            InventoryItem edited = inventoryDAO.getById(firstUser.getId(), firstItemId);
            edited.setName("Updated " + firstItem.getName());
            edited.setQuantity(2);
            assertTrue(inventoryService.update(firstUser.getId(), edited));
            assertEquals(edited.getName(), inventoryDAO.getById(firstUser.getId(), firstItemId).getName());
            assertTrue(inventoryDAO.updateStock(firstUser.getId(), firstItemId, 1));
            assertEquals(1, inventoryDAO.getById(firstUser.getId(), firstItemId).getQuantity());

            NotificationDAO notificationDAO = new NotificationDAO();
            notificationDAO.ensureInventoryAlerts(firstUser.getId());
            assertTrue(notificationDAO.getAll(firstUser.getId()).stream()
                    .anyMatch(notification -> "LOW_STOCK".equals(notification.getType())));
            Map<String, Object> overview = new ReportDAO().getOverview(firstUser.getId());
            assertEquals(4, overview.get("totalItems"));
            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(
                         "SELECT COUNT(*) FROM stock_history WHERE user_id = ? AND item_id = ?")) {
                statement.setLong(1, firstUser.getId());
                statement.setLong(2, firstItemId);
                try (ResultSet result = statement.executeQuery()) {
                    assertTrue(result.next());
                    assertEquals(3, result.getInt(1));
                }
            }

            assertCrossUserCategoryRejected(firstUser.getId(), secondCategories.get(0).getId());
            assertTrue(inventoryDAO.delete(firstUser.getId(), firstItemId));
            assertNull(inventoryDAO.getById(firstUser.getId(), firstItemId));
            assertNotNull(inventoryDAO.getById(secondUser.getId(), secondItemId));
        } catch (Exception exception) {
            testFailure = exception;
            throw exception;
        } catch (Error error) {
            testFailure = error;
            throw error;
        } finally {
            try {
                deleteTestUsers(firstUser, secondUser);
            } catch (SQLException cleanupException) {
                if (testFailure != null) testFailure.addSuppressed(cleanupException);
                else throw cleanupException;
            } finally {
                restoreProperty("DB_URL", oldUrl);
                restoreProperty("DB_USER", oldUser);
                restoreProperty("DB_PASSWORD", oldPassword);
            }
        }
    }

    @Test
    void databaseSettingsPreferTestOverridesAndFallBackToApplicationValues() {
        Map<String, String> environment = Map.of(
                "DB_URL", "jdbc:mysql://localhost:3306/home_inventory",
                "DB_USER", "app-user",
                "TEST_DB_USER", "test-user");
        Properties properties = new Properties();
        properties.setProperty("TEST_DB_URL", "jdbc:mysql://localhost:3307/test_inventory");

        assertEquals("jdbc:mysql://localhost:3307/test_inventory",
                configuredValue("TEST_DB_URL", "DB_URL", environment, properties));
        assertEquals("test-user", configuredValue("TEST_DB_USER", "DB_USER", environment, properties));
        assertEquals("jdbc:mysql://localhost:3306/home_inventory",
                configuredValue("TEST_DB_URL", "DB_URL",
                        Map.of("DB_URL", "jdbc:mysql://localhost:3306/home_inventory"), new Properties()));
        assertNull(configuredValue("TEST_DB_PASSWORD", "DB_PASSWORD", environment, properties));
    }

    private static InventoryItem item(long userId, Category category) {
        InventoryItem item = new InventoryItem();
        item.setUserId(userId);
        item.setCategoryId(category.getId());
        item.setName("Integration item " + UUID.randomUUID());
        item.setQuantity(1);
        item.setPurchasePrice(new BigDecimal("14.50"));
        item.setLocation("Test shelf");
        return item;
    }

    private static void assertCrossUserCategoryRejected(long userId, long otherUsersCategoryId) throws SQLException {
        String sql = "INSERT INTO inventory_items (user_id, category_id, name) VALUES (?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            statement.setLong(2, otherUsersCategoryId);
            statement.setString(3, "Must fail tenant constraint");
            assertThrows(SQLException.class, statement::executeUpdate,
                    "The database must reject linking an item to another user's category.");
        }
    }

    private static void executeSampleData(String email) throws Exception {
        String script = Files.readString(Path.of("database", "sample_data.sql"), StandardCharsets.UTF_8)
                .replaceAll("(?m)^\\s*--.*$", "")
                .replace("your-account@example.com", email);
        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement()) {
            for (String sql : script.split(";")) {
                if (!sql.isBlank()) statement.execute(sql);
            }
        }
    }

    private static void deleteTestUsers(User first, User second) throws SQLException {
        if (first == null && second == null) return;
        long firstId = first == null ? -1 : first.getId();
        long secondId = second == null ? -1 : second.getId();
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                deleteByOwner(connection, "inventory_items", firstId, secondId);
                deleteByOwner(connection, "categories", firstId, secondId);
                try (PreparedStatement statement = connection.prepareStatement(
                        "DELETE FROM users WHERE id = ? OR id = ?")) {
                    statement.setLong(1, firstId);
                    statement.setLong(2, secondId);
                    statement.executeUpdate();
                }
                connection.commit();
            } catch (SQLException exception) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }
                throw exception;
            }
        }
    }

    private static void deleteByOwner(Connection connection, String table, long firstId, long secondId)
            throws SQLException {
        String sql = "DELETE FROM " + table + " WHERE user_id = ? OR user_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, firstId);
            statement.setLong(2, secondId);
            statement.executeUpdate();
        }
    }

    private static String requiredSetting(String testName, String applicationName) {
        String value = configuredValue(testName, applicationName, System.getenv(), System.getProperties());
        if (value == null) {
            throw new IllegalStateException("Set " + testName + " or " + applicationName
                    + " before running the MySQL integration test.");
        }
        return value;
    }

    private static String configuredValue(String testName, String applicationName,
                                          Map<String, String> environment, Properties properties) {
        String value = firstNonBlank(properties.getProperty(testName), environment.get(testName),
                properties.getProperty(applicationName), environment.get(applicationName));
        return value;
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) return value;
        }
        return null;
    }

    private static void restoreProperty(String name, String value) {
        if (value == null) System.clearProperty(name);
        else System.setProperty(name, value);
    }
}
