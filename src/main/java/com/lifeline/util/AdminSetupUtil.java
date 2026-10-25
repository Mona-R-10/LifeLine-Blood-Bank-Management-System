package com.lifeline.util;

import java.util.Scanner;

/**
 * Command-line utility for generating secure password hashes and salts
 * for initializing administrator accounts.
 */
public class AdminSetupUtil {

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("  LifeLine Blood Bank - Admin Credential Generator");
        System.out.println("==================================================");

        String password;
        if (args.length > 0) {
            password = args[0];
        } else {
            System.out.print("Enter password to hash: ");
            try (Scanner scanner = new Scanner(System.in)) {
                if (scanner.hasNextLine()) {
                    password = scanner.nextLine().trim();
                } else {
                    password = "Admin@123";
                }
            }
        }

        if (password.isEmpty()) {
            System.out.println("Password cannot be empty.");
            return;
        }

        String salt = PasswordHasher.generateSalt();
        String hash = PasswordHasher.hashPassword(password, salt);

        System.out.println();
        System.out.println("Generated Salt (hex) : " + salt);
        System.out.println("Generated Hash (hex) : " + hash);
        System.out.println();
        System.out.println("SQL Insert Statement:");
        System.out.printf(
            "INSERT INTO admins (username, password_hash, salt, full_name, email, role, status) VALUES ('admin', '%s', '%s', 'System Administrator', 'admin@lifeline.org', 'ADMIN', 'ACTIVE');%n",
            hash, salt
        );
        System.out.println("==================================================");
    }
}
