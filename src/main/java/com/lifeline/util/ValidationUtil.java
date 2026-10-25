package com.lifeline.util;

import com.lifeline.model.BloodGroup;

import java.time.LocalDate;
import java.time.Period;
import java.util.regex.Pattern;

/**
 * Input validation utility ensuring data integrity and sanitization across controllers.
 */
public final class ValidationUtil {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^[0-9+\\-\\s()]{7,20}$"
    );

    private static final Pattern USERNAME_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9_.-]{3,30}$"
    );

    private ValidationUtil() {
        // Utility class
    }

    public static boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }

    public static boolean isNotBlank(String str) {
        return !isBlank(str);
    }

    public static boolean isValidEmail(String email) {
        if (isBlank(email)) return false;
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        if (isBlank(phone)) return false;
        return PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static boolean isValidUsername(String username) {
        if (isBlank(username)) return false;
        return USERNAME_PATTERN.matcher(username.trim()).matches();
    }

    public static boolean isValidBloodGroup(String group) {
        return BloodGroup.isValid(group);
    }

    public static boolean isPositiveInt(Integer val) {
        return val != null && val > 0;
    }

    public static boolean isNonNegativeInt(Integer val) {
        return val != null && val >= 0;
    }

    /**
     * Checks if a donor meets standard voluntary donation age criteria (18 to 65 years).
     */
    public static boolean isEligibleAge(LocalDate dob) {
        if (dob == null) return false;
        LocalDate today = LocalDate.now();
        if (dob.isAfter(today)) return false;
        int age = Period.between(dob, today).getYears();
        return age >= 18 && age <= 65;
    }

    public static int calculateAge(LocalDate dob) {
        if (dob == null) return 0;
        return Period.between(dob, LocalDate.now()).getYears();
    }

    /**
     * Trims and removes dangerous null characters from user input strings.
     */
    public static String clean(String str) {
        if (str == null) return null;
        return str.replace("\0", "").trim();
    }
}
