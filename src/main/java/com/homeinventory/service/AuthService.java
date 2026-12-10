package com.homeinventory.service;

import com.homeinventory.config.DatabaseConnection;
import com.homeinventory.dao.CategoryDAO;
import com.homeinventory.dao.UserDAO;
import com.homeinventory.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.regex.Pattern;

public class AuthService {
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private final UserDAO userDAO = new UserDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    public User login(String email, String password) throws SQLException {
        String normalizedEmail = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (password == null || password.isBlank()) return null;
        String hash = userDAO.findPasswordHash(normalizedEmail);
        if (hash == null || !BCrypt.checkpw(password, hash)) return null;
        return userDAO.findByEmail(normalizedEmail);
    }

    public void register(String fullName, String email, String password) throws SQLException {
        String name = fullName == null ? "" : fullName.trim();
        String normalizedEmail = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (name.length() < 2 || name.length() > 120) throw new IllegalArgumentException("Enter a name between 2 and 120 characters.");
        if (normalizedEmail.length() > 190 || !EMAIL.matcher(normalizedEmail).matches()) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }
        validatePassword(password);
        String hash = BCrypt.hashpw(password, BCrypt.gensalt(12));
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                long userId;
                try (PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO users (full_name, email, password_hash) VALUES (?, ?, ?)",
                        PreparedStatement.RETURN_GENERATED_KEYS)) {
                    statement.setString(1, name);
                    statement.setString(2, normalizedEmail);
                    statement.setString(3, hash);
                    statement.executeUpdate();
                    try (ResultSet keys = statement.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("Creating the account did not return an ID.");
                        userId = keys.getLong(1);
                    }
                }
                categoryDAO.insertDefaults(connection, userId);
                connection.commit();
            } catch (SQLException exception) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }
                if (exception.getErrorCode() == 1062) {
                    throw new IllegalArgumentException("An account with that email already exists.", exception);
                }
                throw exception;
            }
        }
    }

    static void validatePassword(String password) {
        if (password == null || password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Your password must be at least 8 characters and no more than 72 UTF-8 bytes.");
        }
    }
}
