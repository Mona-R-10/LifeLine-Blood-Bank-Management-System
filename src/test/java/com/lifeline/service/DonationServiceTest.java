package com.lifeline.service;

import com.lifeline.dao.DonationDao;
import com.lifeline.dao.DonorDao;
import com.lifeline.dao.InventoryDao;
import com.lifeline.dao.StockTransactionDao;
import com.lifeline.model.BloodInventory;
import com.lifeline.model.Donation;
import com.lifeline.model.Donor;
import com.lifeline.util.DatabaseUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DonationServiceTest {

    @Mock
    private DonationDao donationDao;

    @Mock
    private DonorDao donorDao;

    @Mock
    private InventoryDao inventoryDao;

    @Mock
    private StockTransactionDao stockTransactionDao;

    @Mock
    private DataSource dataSource;

    @Mock
    private Connection connection;

    private DonationService donationService;

    @BeforeEach
    void setUp() throws SQLException {
        DatabaseUtil.setDataSource(dataSource);
        lenient().when(dataSource.getConnection()).thenReturn(connection);
        donationService = new DonationService(donationDao, donorDao, inventoryDao, stockTransactionDao);
    }

    @AfterEach
    void tearDown() {
        DatabaseUtil.setDataSource(null);
    }

    @Test
    @DisplayName("Approved donation should atomically insert record, increase stock, and update donor date")
    void testRecordApprovedDonationSuccess() throws Exception {
        Donor donor = new Donor();
        donor.setDonorId(1);
        donor.setFullName("Aarav Sharma");
        donor.setBloodGroup("O+");

        when(donorDao.findById(1)).thenReturn(donor);

        Donation donation = new Donation();
        donation.setDonorId(1);
        donation.setBloodGroup("O+");
        donation.setUnitsCollected(1);
        donation.setDonationDate(LocalDate.now());
        donation.setStatus("APPROVED");

        when(donationDao.insert(eq(donation), eq(connection))).thenReturn(true);

        BloodInventory currentStock = new BloodInventory("O+", 10, 0, 2, 5);
        when(inventoryDao.getByBloodGroupForUpdate(eq("O+"), eq(connection))).thenReturn(currentStock);
        when(inventoryDao.updateAvailableUnits(eq("O+"), eq(1), eq(connection))).thenReturn(true);

        assertDoesNotThrow(() -> donationService.recordDonation(donation));

        // Verify transaction lifecycle
        verify(connection).setAutoCommit(false);
        verify(donationDao).insert(eq(donation), eq(connection));
        verify(inventoryDao).updateAvailableUnits("O+", 1, connection);
        verify(donorDao).updateLastDonationDate(1, donation.getDonationDate(), connection);
        verify(stockTransactionDao).insert(any(), eq(connection));
        verify(connection).commit();
        verify(connection, never()).rollback();
    }

    @Test
    @DisplayName("Pending or Rejected donation must NOT increase available inventory")
    void testRecordPendingDonationDoesNotIncreaseStock() throws Exception {
        Donor donor = new Donor();
        donor.setDonorId(1);
        donor.setFullName("Aarav Sharma");
        when(donorDao.findById(1)).thenReturn(donor);

        Donation donation = new Donation();
        donation.setDonorId(1);
        donation.setBloodGroup("A+");
        donation.setUnitsCollected(1);
        donation.setDonationDate(LocalDate.now());
        donation.setStatus("PENDING");

        when(donationDao.insert(eq(donation), eq(connection))).thenReturn(true);

        assertDoesNotThrow(() -> donationService.recordDonation(donation));

        verify(donationDao).insert(eq(donation), eq(connection));
        // Verify inventory was NOT updated
        verify(inventoryDao, never()).updateAvailableUnits(anyString(), anyInt(), any());
        verify(donorDao, never()).updateLastDonationDate(anyInt(), any(), any());
        verify(connection).commit();
    }

    @Test
    @DisplayName("Failed donation transaction should roll back completely")
    void testDonationTransactionRollbackOnError() throws Exception {
        Donor donor = new Donor();
        donor.setDonorId(1);
        donor.setFullName("Aarav Sharma");
        when(donorDao.findById(1)).thenReturn(donor);

        Donation donation = new Donation();
        donation.setDonorId(1);
        donation.setBloodGroup("O+");
        donation.setUnitsCollected(1);
        donation.setDonationDate(LocalDate.now());
        donation.setStatus("APPROVED");

        // Simulate error during insert
        when(donationDao.insert(eq(donation), eq(connection))).thenThrow(new SQLException("Database disk full"));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> donationService.recordDonation(donation));
        assertTrue(ex.getMessage().contains("Database disk full"));

        // Verify rollback was invoked
        verify(connection).rollback();
        verify(connection, never()).commit();
    }
}
