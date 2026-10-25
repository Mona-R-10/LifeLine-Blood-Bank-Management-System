package com.lifeline.service;

import com.lifeline.dao.InventoryDao;
import com.lifeline.dao.StockTransactionDao;
import com.lifeline.model.BloodInventory;
import com.lifeline.model.StockTransaction;
import com.lifeline.util.DatabaseUtil;
import com.lifeline.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Service managing Blood Inventory operations with strict database transaction isolation,
 * pessimistic row locking, non-negative stock enforcement, and audit trail creation.
 */
public class InventoryService {

    private static final Logger logger = LoggerFactory.getLogger(InventoryService.class);
    private final InventoryDao inventoryDao;
    private final StockTransactionDao stockTransactionDao;

    public InventoryService() {
        this.inventoryDao = new InventoryDao();
        this.stockTransactionDao = new StockTransactionDao();
    }

    public InventoryService(InventoryDao inventoryDao, StockTransactionDao stockTransactionDao) {
        this.inventoryDao = inventoryDao;
        this.stockTransactionDao = stockTransactionDao;
    }

    public List<BloodInventory> getAllInventory() {
        return inventoryDao.getAllInventory();
    }

    public BloodInventory getInventoryByBloodGroup(String bloodGroup) {
        if (!ValidationUtil.isValidBloodGroup(bloodGroup)) {
            throw new IllegalArgumentException("Invalid blood group: " + bloodGroup);
        }
        return inventoryDao.getByBloodGroup(bloodGroup);
    }

    /**
     * Adjusts inventory stock count within an isolated database transaction.
     * Uses SELECT ... FOR UPDATE to prevent race conditions.
     *
     * @param bloodGroup   Blood group to adjust
     * @param delta        Units to add (positive) or deduct (negative)
     * @param reason       Mandatory reason for audit trail
     * @param performedBy  Admin username performing the adjustment
     */
    public void adjustStock(String bloodGroup, int delta, String reason, String performedBy) {
        if (!ValidationUtil.isValidBloodGroup(bloodGroup)) {
            throw new IllegalArgumentException("Invalid blood group: " + bloodGroup);
        }
        if (delta == 0) {
            throw new IllegalArgumentException("Adjustment units cannot be zero.");
        }
        if (ValidationUtil.isBlank(reason)) {
            throw new IllegalArgumentException("A mandatory reason must be provided for every stock adjustment.");
        }
        if (ValidationUtil.isBlank(performedBy)) {
            performedBy = "System";
        }

        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            conn.setAutoCommit(false);

            // 1. Pessimistic row locking
            BloodInventory current = inventoryDao.getByBloodGroupForUpdate(bloodGroup, conn);
            if (current == null) {
                throw new IllegalStateException("Blood inventory record not found for blood group: " + bloodGroup);
            }

            int prevStock = current.getAvailableUnits();
            int newStock = prevStock + delta;
            if (newStock < 0) {
                throw new IllegalArgumentException(
                        String.format("Cannot deduct %d units from blood group %s (Current available: %d). Negative stock is disallowed.",
                                Math.abs(delta), bloodGroup, prevStock)
                );
            }

            // 2. Update stock count
            boolean updated = inventoryDao.setAvailableUnits(bloodGroup, newStock, conn);
            if (!updated) {
                throw new IllegalStateException("Failed to update inventory record.");
            }

            // 3. Record audit trail
            String type = delta > 0 ? "ADJUSTMENT_ADD" : "ADJUSTMENT_REMOVE";
            StockTransaction tx = new StockTransaction(
                    bloodGroup, type, delta, prevStock, newStock, null, reason.trim(), performedBy.trim()
            );
            stockTransactionDao.insert(tx, conn);

            conn.commit();
            logger.info("Stock adjusted for group {}: {} units (prev: {}, new: {}) by {}",
                    bloodGroup, delta, prevStock, newStock, performedBy);
        } catch (Exception e) {
            DatabaseUtil.rollback(conn);
            logger.error("Failed to adjust inventory for group {}", bloodGroup, e);
            if (e instanceof RuntimeException re) {
                throw re;
            }
            throw new RuntimeException("Database error during inventory adjustment: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {}
                DatabaseUtil.close(conn);
            }
        }
    }

    public boolean updateLowStockThreshold(String bloodGroup, int threshold) {
        if (!ValidationUtil.isValidBloodGroup(bloodGroup)) {
            throw new IllegalArgumentException("Invalid blood group: " + bloodGroup);
        }
        if (threshold < 0) {
            throw new IllegalArgumentException("Low stock threshold cannot be negative.");
        }
        return inventoryDao.updateThreshold(bloodGroup, threshold);
    }

    public List<StockTransaction> getStockHistory(String bloodGroup, String transactionType, int page, int pageSize) {
        int limit = pageSize > 0 ? pageSize : 15;
        int offset = Math.max(0, (page - 1) * limit);
        return stockTransactionDao.findAll(bloodGroup, transactionType, offset, limit);
    }

    public int countStockHistory(String bloodGroup, String transactionType) {
        return stockTransactionDao.count(bloodGroup, transactionType);
    }
}
