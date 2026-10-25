package com.lifeline.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Enumeration representing the 8 standard human blood groups
 * along with administrative compatibility reference rules.
 * 
 * Note: Compatibility lists are provided for administrative guidance only
 * and do NOT replace clinical crossmatching by certified medical professionals.
 */
public enum BloodGroup {
    A_POS("A+"),
    A_NEG("A-"),
    B_POS("B+"),
    B_NEG("B-"),
    AB_POS("AB+"),
    AB_NEG("AB-"),
    O_POS("O+"),
    O_NEG("O-");

    private final String code;

    BloodGroup(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static boolean isValid(String code) {
        if (code == null) return false;
        String trimmed = code.trim().toUpperCase();
        for (BloodGroup bg : values()) {
            if (bg.code.equalsIgnoreCase(trimmed)) {
                return true;
            }
        }
        return false;
    }

    public static BloodGroup fromCode(String code) {
        if (code == null) return null;
        String trimmed = code.trim().toUpperCase();
        for (BloodGroup bg : values()) {
            if (bg.code.equalsIgnoreCase(trimmed)) {
                return bg;
            }
        }
        throw new IllegalArgumentException("Unknown blood group: " + code);
    }

    public static List<String> getAllCodes() {
        return Arrays.asList("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");
    }

    /**
     * Returns the blood groups that can donate to this recipient group (Red Blood Cells).
     */
    public List<String> getCompatibleDonorGroups() {
        return switch (this) {
            case O_NEG -> Collections.singletonList("O-");
            case O_POS -> Arrays.asList("O+", "O-");
            case A_NEG -> Arrays.asList("A-", "O-");
            case A_POS -> Arrays.asList("A+", "A-", "O+", "O-");
            case B_NEG -> Arrays.asList("B-", "O-");
            case B_POS -> Arrays.asList("B+", "B-", "O+", "O-");
            case AB_NEG -> Arrays.asList("AB-", "A-", "B-", "O-");
            case AB_POS -> Arrays.asList("AB+", "AB-", "A+", "A-", "B+", "B-", "O+", "O-");
        };
    }
}
