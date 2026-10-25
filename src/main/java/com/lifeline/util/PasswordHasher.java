package com.lifeline.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.HexFormat;

/**
 * Secure password hashing utility using PBKDF2 with HMAC-SHA512.
 * Adheres to OWASP password storage recommendations using Java standard library.
 */
public final class PasswordHasher {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA512";
    private static final int ITERATIONS = 120_000;
    private static final int KEY_LENGTH = 256; // bits
    private static final int SALT_BYTES = 16;  // 128 bits
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private PasswordHasher() {
        // Utility class
    }

    /**
     * Generates a cryptographically secure random salt in hex string format.
     */
    public static String generateSalt() {
        byte[] salt = new byte[SALT_BYTES];
        SECURE_RANDOM.nextBytes(salt);
        return HexFormat.of().formatHex(salt);
    }

    /**
     * Hashes a plaintext password with the provided hex salt.
     *
     * @param password Plaintext password
     * @param saltHex  Hex-encoded salt string
     * @return Hex-encoded password hash
     */
    public static String hashPassword(String password, String saltHex) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }
        if (saltHex == null || saltHex.isEmpty()) {
            throw new IllegalArgumentException("Salt cannot be empty");
        }

        try {
            byte[] salt = HexFormat.of().parseHex(saltHex);
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
            byte[] hash = factory.generateSecret(spec).getEncoded();
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Error computing password hash", e);
        }
    }

    /**
     * Verifies whether the provided plaintext password matches the stored hash and salt.
     * Uses constant-time comparison to prevent timing attacks.
     *
     * @param password        Plaintext password attempted
     * @param storedHashHex   Stored hex hash
     * @param storedSaltHex   Stored hex salt
     * @return true if password matches, false otherwise
     */
    public static boolean verifyPassword(String password, String storedHashHex, String storedSaltHex) {
        if (password == null || storedHashHex == null || storedSaltHex == null) {
            return false;
        }

        try {
            String computedHash = hashPassword(password, storedSaltHex);
            byte[] expectedBytes = HexFormat.of().parseHex(storedHashHex);
            byte[] actualBytes = HexFormat.of().parseHex(computedHash);

            if (expectedBytes.length != actualBytes.length) {
                return false;
            }

            // Constant-time comparison
            int result = 0;
            for (int i = 0; i < expectedBytes.length; i++) {
                result |= expectedBytes[i] ^ actualBytes[i];
            }
            return result == 0;
        } catch (Exception e) {
            return false;
        }
    }
}
