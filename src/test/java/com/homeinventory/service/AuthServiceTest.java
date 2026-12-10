package com.homeinventory.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuthServiceTest {
    @Test
    void enforcesBcryptUtf8ByteLimit() {
        assertDoesNotThrow(() -> AuthService.validatePassword("A".repeat(72)));
        assertDoesNotThrow(() -> AuthService.validatePassword("界".repeat(24)));
        assertThrows(IllegalArgumentException.class, () -> AuthService.validatePassword("A".repeat(73)));
        assertThrows(IllegalArgumentException.class, () -> AuthService.validatePassword("界".repeat(25)));
        assertThrows(IllegalArgumentException.class, () -> AuthService.validatePassword("short"));
    }
}
