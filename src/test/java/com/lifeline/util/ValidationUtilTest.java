package com.lifeline.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ValidationUtilTest {

    @Test
    @DisplayName("Should recognize all eight valid blood groups and reject invalid ones")
    void testBloodGroupValidation() {
        String[] validGroups = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        for (String bg : validGroups) {
            assertTrue(ValidationUtil.isValidBloodGroup(bg), "Expected " + bg + " to be valid");
            assertTrue(ValidationUtil.isValidBloodGroup(bg.toLowerCase()), "Expected case-insensitive validation for " + bg);
        }

        String[] invalidGroups = {"C+", "A", "O", "AB", "XY-", "", null, "123"};
        for (String bg : invalidGroups) {
            assertFalse(ValidationUtil.isValidBloodGroup(bg), "Expected " + bg + " to be invalid");
        }
    }

    @Test
    @DisplayName("Should validate phone numbers properly")
    void testPhoneValidation() {
        assertTrue(ValidationUtil.isValidPhone("9876543210"));
        assertTrue(ValidationUtil.isValidPhone("+91 98765 43210"));
        assertTrue(ValidationUtil.isValidPhone("(022) 2500-1122"));

        assertFalse(ValidationUtil.isValidPhone("123")); // too short
        assertFalse(ValidationUtil.isValidPhone(""));
        assertFalse(ValidationUtil.isValidPhone(null));
        assertFalse(ValidationUtil.isValidPhone("phone_number_abc"));
    }

    @Test
    @DisplayName("Should validate email addresses properly")
    void testEmailValidation() {
        assertTrue(ValidationUtil.isValidEmail("donor@example.com"));
        assertTrue(ValidationUtil.isValidEmail("first.last@hospital.org.in"));

        assertFalse(ValidationUtil.isValidEmail("plainaddress"));
        assertFalse(ValidationUtil.isValidEmail("@missingusername.com"));
        assertFalse(ValidationUtil.isValidEmail("user@.com"));
        assertFalse(ValidationUtil.isValidEmail(""));
        assertFalse(ValidationUtil.isValidEmail(null));
    }

    @Test
    @DisplayName("Should validate voluntary donor age eligibility between 18 and 65 years")
    void testDonorAgeEligibility() {
        LocalDate today = LocalDate.now();

        // 25 years old -> Eligible
        LocalDate age25 = today.minusYears(25);
        assertTrue(ValidationUtil.isEligibleAge(age25));

        // 18 years old -> Eligible
        LocalDate age18 = today.minusYears(18);
        assertTrue(ValidationUtil.isEligibleAge(age18));

        // 65 years old -> Eligible
        LocalDate age65 = today.minusYears(65);
        assertTrue(ValidationUtil.isEligibleAge(age65));

        // 16 years old -> Ineligible
        LocalDate age16 = today.minusYears(16);
        assertFalse(ValidationUtil.isEligibleAge(age16));

        // 70 years old -> Ineligible
        LocalDate age70 = today.minusYears(70);
        assertFalse(ValidationUtil.isEligibleAge(age70));

        // Future birth date -> Ineligible
        LocalDate future = today.plusDays(10);
        assertFalse(ValidationUtil.isEligibleAge(future));

        assertFalse(ValidationUtil.isEligibleAge(null));
    }
}
