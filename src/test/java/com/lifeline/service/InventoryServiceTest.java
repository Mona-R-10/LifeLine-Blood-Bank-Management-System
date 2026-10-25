package com.lifeline.service;

import com.lifeline.dao.InventoryDao;
import com.lifeline.dao.StockTransactionDao;
import com.lifeline.model.BloodInventory;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryDao inventoryDao;

    @Mock
    private StockTransactionDao stockTransactionDao;

    @Mock
    private DataSource dataSource;

    @Mock
    private Connection connection;

    private InventoryService inventoryService;

    @BeforeEach
    void setUp() throws SQLException {
        DatabaseUtil.setDataSource(dataSource);
        lenient().when(dataSource.getConnection()).thenReturn(connection);
        inventoryService = new InventoryService(inventoryDao, stockTransactionDao);
    }

    @AfterEach
    void tearDown() {
        DatabaseUtil.setDataSource(null);
    }

    @Test
    @DisplayName("Should successfully adjust stock upward with audit trail")
    void testAdjustStockPositiveSuccess() throws Exception {
        BloodInventory inv = new BloodInventory("AB+", 5, 0, 1, 2);
        when(inventoryDao.getByBloodGroupForUpdate(eq("AB+"), eq(connection))).thenReturn(inv);
        when(inventoryDao.setAvailableUnits(eq("AB+"), eq(8), eq(connection))).thenReturn(true);

        assertDoesNotThrow(() -> inventoryService.adjustStock("AB+", 3, "Routine donation drive reconciliation", "admin"));

        verify(connection).setAutoCommit(false);
        verify(inventoryDao).setAvailableUnits("AB+", 8, connection);
        verify(stockTransactionDao).insert(any(), eq(connection));
        verify(connection).commit();
    }

    @Test
    @DisplayName("Deduction that would result in negative inventory must be rejected")
    void testPreventNegativeInventory() throws Exception {
        // Current available = 2 units, attempting to deduct 5 units -> -3 (Disallowed)
        BloodInventory inv = new BloodInventory("O-", 2, 0, 0, 4);
        when(inventoryDao.getByBloodGroupForUpdate(eq("O-"), eq(connection))).thenReturn(inv);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> inventoryService.adjustStock("O-", -5, "Expired unit disposal", "admin"));
        assertTrue(ex.getMessage().contains("Negative stock is disallowed"));

        verify(inventoryDao, never()).setAvailableUnits(anyString(), anyInt(), any());
        verify(connection).rollback();
    }

    @Test
    @DisplayName("Stock adjustment without a mandatory reason must be rejected")
    void testMandatoryReasonEnforced() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> inventoryService.adjustStock("A+", 1, "   ", "admin"));
        assertTrue(ex.getMessage().contains("mandatory reason must be provided"));
    }
}
