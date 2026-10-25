package com.lifeline.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BloodGroupTest {

    @Test
    @DisplayName("Should contain all eight standard blood groups")
    void testAllEightGroupsPresent() {
        List<String> codes = BloodGroup.getAllCodes();
        assertEquals(8, codes.size());
        assertTrue(codes.contains("A+"));
        assertTrue(codes.contains("A-"));
        assertTrue(codes.contains("B+"));
        assertTrue(codes.contains("B-"));
        assertTrue(codes.contains("AB+"));
        assertTrue(codes.contains("AB-"));
        assertTrue(codes.contains("O+"));
        assertTrue(codes.contains("O-"));
    }

    @Test
    @DisplayName("Should verify red blood cell compatibility reference rules")
    void testCompatibilityGuidance() {
        // Universal Recipient (AB+)
        BloodGroup abPos = BloodGroup.fromCode("AB+");
        assertEquals(8, abPos.getCompatibleDonorGroups().size());

        // Universal Donor Recipient (O-)
        BloodGroup oNeg = BloodGroup.fromCode("O-");
        assertEquals(List.of("O-"), oNeg.getCompatibleDonorGroups());

        // O+ recipient can receive O+ and O-
        BloodGroup oPos = BloodGroup.fromCode("O+");
        assertTrue(oPos.getCompatibleDonorGroups().contains("O+"));
        assertTrue(oPos.getCompatibleDonorGroups().contains("O-"));
        assertFalse(oPos.getCompatibleDonorGroups().contains("A+"));

        // A+ recipient can receive A+, A-, O+, O-
        BloodGroup aPos = BloodGroup.fromCode("A+");
        assertEquals(List.of("A+", "A-", "O+", "O-"), aPos.getCompatibleDonorGroups());
    }
}
