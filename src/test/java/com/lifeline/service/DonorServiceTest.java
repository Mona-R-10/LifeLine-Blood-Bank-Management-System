package com.lifeline.service;

import com.lifeline.dao.DonorDao;
import com.lifeline.model.Donor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DonorServiceTest {

    @Mock
    private DonorDao donorDao;

    private DonorService donorService;

    @BeforeEach
    void setUp() {
        donorService = new DonorService(donorDao);
    }

    @Test
    @DisplayName("Should successfully register valid voluntary donor")
    void testRegisterDonorSuccess() {
        Donor donor = new Donor();
        donor.setFullName("Aarav Sharma");
        donor.setDateOfBirth(LocalDate.now().minusYears(25));
        donor.setGender("Male");
        donor.setBloodGroup("O+");
        donor.setPhone("9876543210");
        donor.setCity("Mumbai");

        when(donorDao.findByPhone("9876543210")).thenReturn(null);
        when(donorDao.insert(donor)).thenReturn(true);

        assertDoesNotThrow(() -> donorService.registerDonor(donor));
        verify(donorDao).insert(donor);
    }

    @Test
    @DisplayName("Should reject donor registration if under 18 years old")
    void testRejectUnderageDonor() {
        Donor donor = new Donor();
        donor.setFullName("Young Donor");
        donor.setDateOfBirth(LocalDate.now().minusYears(16)); // 16 yrs old
        donor.setGender("Female");
        donor.setBloodGroup("A+");
        donor.setPhone("9811223344");
        donor.setCity("Pune");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> donorService.registerDonor(donor));
        assertTrue(ex.getMessage().contains("must be between 18 and 65 years"));
        verify(donorDao, never()).insert(any());
    }

    @Test
    @DisplayName("Should reject donor registration with duplicate phone number")
    void testRejectDuplicatePhone() {
        Donor donor = new Donor();
        donor.setFullName("Duplicate Phone User");
        donor.setDateOfBirth(LocalDate.now().minusYears(30));
        donor.setGender("Male");
        donor.setBloodGroup("B+");
        donor.setPhone("9876543210");
        donor.setCity("Mumbai");

        Donor existing = new Donor();
        existing.setDonorId(5);
        existing.setPhone("9876543210");

        when(donorDao.findByPhone("9876543210")).thenReturn(existing);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> donorService.registerDonor(donor));
        assertTrue(ex.getMessage().contains("already registered"));
        verify(donorDao, never()).insert(any());
    }
}
