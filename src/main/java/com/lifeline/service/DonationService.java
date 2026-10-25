package com.lifeline.service;

import com.lifeline.dao.DonationDao;
import com.lifeline.dao.DonorDao;
import com.lifeline.dao.InventoryDao;
import com.lifeline.dao.StockTransactionDao;
import com.lifeline.model.BloodInventory;
import com.lifeline.model.Donation;
import com.lifeline.model.Donor;
import com.lifeline.model.StockTransaction;
import com.lifeline.util.DatabaseUtil;
import com.lifeline.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Service managing blood donation records and inventory increases via atomic transactions.
 */
public class DonationService {

    private static final Logger logger = LoggerFactory.getLogger(DonationService.class);

    private final DonationDao donationDao;
    private final DonorDao donorDao;
    private final InventoryDao inventoryDao;
    private final StockTransactionDao stockTransactionDao;

    public DonationService() {
        this.donationDao = new DonationDao();
        this.donorDao = new DonorDao();
        this.inventoryDao = new InventoryDao();
        this.stockTransactionDao = new StockTransactionDao();
    }

    public DonationService(DonationDao donationDao, DonorDao donorDao,
                           InventoryDao inventoryDao, StockTransactionDao stockTransactionDao) {
        this.donationDao = donationDao;
        this.donorDao = donorDao;
        this.inventoryDao = inventoryDao;
        this.stockTransactionDao = stockTransactionDao;
    }

    /**
     * Records a donation.
     * If the donation status is APPROVED, atomically increases available inventory,
     * updates the donor's last donation date, and records an audit log.
     * All database updates happen within a single ACID transaction.
     */
    public void recordDonation(Donation donation) {
        validateDonation(donation);

        Donor donor = donorDao.findById(donation.getDonorId());
        if (donor == null) {
            throw new IllegalArgumentException("Donor with ID " + donation.getDonorId() + " does not exist.");
        }

        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            conn.setAutoCommit(false);

            // 1. Insert donation record
            boolean inserted = donationDao.insert(donation, conn);
            if (!inserted) {
                throw new IllegalStateException("Failed to insert donation record.");
            }

            // 2. Only APPROVED donations increase available stock
            if ("APPROVED".equalsIgnoreCase(donation.getStatus())) {
                BloodInventory inventory = inventoryDao.getByBloodGroupForUpdate(donation.getBloodGroup(), conn);
                if (inventory == null) {
                    throw new IllegalStateException("Inventory record not found for blood group: " + donation.getBloodGroup());
                }

                int prevStock = inventory.getAvailableUnits();
                int newStock = prevStock + donation.getUnitsCollected();

                boolean updatedStock = inventoryDao.updateAvailableUnits(donation.getBloodGroup(), donation.getUnitsCollected(), conn);
                if (!updatedStock) {
                    throw new IllegalStateException("Failed to update inventory stock for group " + donation.getBloodGroup());
                }

                // 3. Record stock transaction audit entry
                String reason = String.format("Voluntary donation from donor %s (ID: %d)", donor.getFullName(), donor.getDonorId());
                StockTransaction tx = new StockTransaction(
                        donation.getBloodGroup(), "DONATION", donation.getUnitsCollected(),
                        prevStock, newStock, donation.getDonationId(), reason,
                        donation.getRecordedBy() != null ? donation.getRecordedBy() : "System"
                );
                stockTransactionDao.insert(tx, conn);

                // 4. Update donor's last donation date
                donorDao.updateLastDonationDate(donor.getDonorId(), donation.getDonationDate(), conn);
            }

            conn.commit();
            logger.info("Donation recorded successfully: ID {} (Donor: {}, Units: {}, Status: {})",
                    donation.getDonationId(), donor.getFullName(), donation.getUnitsCollected(), donation.getStatus());
        } catch (Exception e) {
            DatabaseUtil.rollback(conn);
            logger.error("Failed to record donation", e);
            if (e instanceof RuntimeException re) {
                throw re;
            }
            throw new RuntimeException("Database transaction error: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {}
                DatabaseUtil.close(conn);
            }
        }
    }

    public Donation getDonationById(int donationId) {
        if (donationId <= 0) return null;
        return donationDao.findById(donationId);
    }

    public List<Donation> listDonations(String search, String bloodGroup, String status,
                                        LocalDate startDate, LocalDate endDate, int page, int pageSize) {
        int limit = pageSize > 0 ? pageSize : 10;
        int offset = Math.max(0, (page - 1) * limit);
        return donationDao.findAll(search, bloodGroup, status, startDate, endDate, offset, limit);
    }

    public int countDonations(String search, String bloodGroup, String status, LocalDate startDate, LocalDate endDate) {
        return donationDao.count(search, bloodGroup, status, startDate, endDate);
    }

    private void validateDonation(Donation donation) {
        if (donation == null) {
            throw new IllegalArgumentException("Donation record cannot be empty.");
        }
        if (donation.getDonorId() <= 0) {
            throw new IllegalArgumentException("Valid donor ID is required.");
        }
        if (!ValidationUtil.isValidBloodGroup(donation.getBloodGroup())) {
            throw new IllegalArgumentException("Invalid blood group: " + donation.getBloodGroup());
        }
        if (!ValidationUtil.isPositiveInt(donation.getUnitsCollected())) {
            throw new IllegalArgumentException("Units collected must be greater than zero.");
        }
        if (donation.getDonationDate() == null) {
            throw new IllegalArgumentException("Donation date is required.");
        }
        if (donation.getDonationDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Donation date cannot be in the future.");
        }
    }
}
