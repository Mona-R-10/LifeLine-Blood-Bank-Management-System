package com.lifeline.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {

    @Test
    @DisplayName("Should successfully hash and verify matching password")
    void testHashAndVerifySuccess() {
        String password = "Admin@Secure2026";
        String salt = PasswordHasher.generateSalt();
        assertNotNull(salt);
        assertEquals(32, salt.length()); // 16 bytes = 32 hex chars

        String hash = PasswordHasher.hashPassword(password, salt);
        assertNotNull(hash);
        assertFalse(hash.isEmpty());

        boolean matches = PasswordHasher.verifyPassword(password, hash, salt);
        assertTrue(matches, "Valid password must verify against its hash and salt");
    }

    @Test
    @DisplayName("Should reject incorrect password")
    void testVerifyWrongPassword() {
        String salt = PasswordHasher.generateSalt();
        String hash = PasswordHasher.hashPassword("CorrectPassword123", salt);

        boolean matches = PasswordHasher.verifyPassword("WrongPassword!", hash, salt);
        assertFalse(matches, "Incorrect password must be rejected");
    }

    @Test
    @DisplayName("Should produce different salts each time")
    void testSaltUniqueness() {
        String salt1 = PasswordHasher.generateSalt();
        String salt2 = PasswordHasher.generateSalt();
        assertNotEquals(salt1, salt2, "Generated salts must be cryptographically unique");
    }

    @Test
    @DisplayName("Should reject null or empty password")
    void testNullOrEmptyPassword() {
        String salt = PasswordHasher.generateSalt();
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hashPassword("", salt));
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hashPassword(null, salt));
        assertFalse(PasswordHasher.verifyPassword(null, "hash", salt));
        assertFalse(PasswordHasher.verifyPassword("pass", null, salt));
        assertFalse(PasswordHasher.verifyPassword("pass", "hash", null));
    }
}
