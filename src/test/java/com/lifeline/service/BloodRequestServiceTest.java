package com.lifeline.service;

import com.lifeline.dao.BloodIssueDao;
import com.lifeline.dao.BloodRequestDao;
import com.lifeline.dao.InventoryDao;
import com.lifeline.dao.RecipientDao;
import com.lifeline.dao.StockTransactionDao;
import com.lifeline.model.BloodInventory;
import com.lifeline.model.BloodRequest;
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
class BloodRequestServiceTest {

    @Mock
    private BloodRequestDao requestDao;

    @Mock
    private RecipientDao recipientDao;

    @Mock
    private InventoryDao inventoryDao;

    @Mock
    private BloodIssueDao issueDao;

    @Mock
    private StockTransactionDao stockTransactionDao;

    @Mock
    private DataSource dataSource;

    @Mock
    private Connection connection;

    private BloodRequestService requestService;

    @BeforeEach
    void setUp() throws SQLException {
        DatabaseUtil.setDataSource(dataSource);
        lenient().when(dataSource.getConnection()).thenReturn(connection);
        requestService = new BloodRequestService(requestDao, recipientDao, inventoryDao, issueDao, stockTransactionDao);
    }

    @AfterEach
    void tearDown() {
        DatabaseUtil.setDataSource(null);
    }

    @Test
    @DisplayName("Issuing blood should atomically reduce stock, log issue, and update request")
    void testIssueBloodSuccess() throws Exception {
        BloodRequest req = new BloodRequest();
        req.setRequestId(10);
        req.setBloodGroup("A+");
        req.setUnitsRequested(2);
        req.setUnitsIssued(0);
        req.setStatus("APPROVED");

        when(requestDao.findByIdForUpdate(eq(10), eq(connection))).thenReturn(req);

        BloodInventory inv = new BloodInventory("A+", 5, 0, 1, 3);
        when(inventoryDao.getByBloodGroupForUpdate(eq("A+"), eq(connection))).thenReturn(inv);
        when(inventoryDao.updateAvailableUnits(eq("A+"), eq(-2), eq(connection))).thenReturn(true);

        assertDoesNotThrow(() -> requestService.issueBlood(10, 2, "admin", "Trauma emergency"));

        verify(connection).setAutoCommit(false);
        verify(inventoryDao).updateAvailableUnits("A+", -2, connection);
        verify(inventoryDao).incrementIssuedUnits("A+", 2, connection);
        verify(issueDao).insert(any(), eq(connection));
        verify(stockTransactionDao).insert(any(), eq(connection));
        verify(requestDao).updateUnitsIssued(10, 2, "ISSUED", connection);
        verify(connection).commit();
    }

    @Test
    @DisplayName("Insufficient stock in inventory should prevent issuance and rollback")
    void testInsufficientStockPreventsIssuance() throws Exception {
        BloodRequest req = new BloodRequest();
        req.setRequestId(11);
        req.setBloodGroup("O-");
        req.setUnitsRequested(3);
        req.setUnitsIssued(0);
        req.setStatus("APPROVED");

        when(requestDao.findByIdForUpdate(eq(11), eq(connection))).thenReturn(req);

        // Only 1 unit in bank, but request wants 2
        BloodInventory inv = new BloodInventory("O-", 1, 0, 0, 2);
        when(inventoryDao.getByBloodGroupForUpdate(eq("O-"), eq(connection))).thenReturn(inv);

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> requestService.issueBlood(11, 2, "admin", "Urgent surgery"));
        assertTrue(ex.getMessage().contains("Insufficient stock"));

        verify(inventoryDao, never()).updateAvailableUnits(anyString(), anyInt(), any());
        verify(issueDao, never()).insert(any(), any());
        verify(connection).rollback();
    }

    @Test
    @DisplayName("Attempting duplicate or excess issue beyond requested units must be rejected")
    void testPreventOverIssuance() throws Exception {
        BloodRequest req = new BloodRequest();
        req.setRequestId(12);
        req.setBloodGroup("B+");
        req.setUnitsRequested(2);
        req.setUnitsIssued(2); // Already fully issued!
        req.setStatus("ISSUED");

        when(requestDao.findByIdForUpdate(eq(12), eq(connection))).thenReturn(req);

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> requestService.issueBlood(12, 1, "admin", "Extra blood attempt"));
        assertTrue(ex.getMessage().contains("already been fully fulfilled"));

        verify(connection).rollback();
    }
}
