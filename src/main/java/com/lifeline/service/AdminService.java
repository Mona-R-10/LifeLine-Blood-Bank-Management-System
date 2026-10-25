package com.lifeline.service;

import com.lifeline.dao.AdminDao;
import com.lifeline.dao.BloodRequestDao;
import com.lifeline.dao.DonationDao;
import com.lifeline.dao.DonorDao;
import com.lifeline.dao.InventoryDao;
import com.lifeline.dao.RecipientDao;
import com.lifeline.model.Admin;
import com.lifeline.model.DashboardStats;
import com.lifeline.util.PasswordHasher;
import com.lifeline.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Service handling Administrator authentication, dashboard aggregation, and profile updates.
 */
public class AdminService {

    private static final Logger logger = LoggerFactory.getLogger(AdminService.class);

    private final AdminDao adminDao;
    private final DonorDao donorDao;
    private final RecipientDao recipientDao;
    private final InventoryDao inventoryDao;
    private final DonationDao donationDao;
    private final BloodRequestDao bloodRequestDao;

    public AdminService() {
        this.adminDao = new AdminDao();
        this.donorDao = new DonorDao();
        this.recipientDao = new RecipientDao();
        this.inventoryDao = new InventoryDao();
        this.donationDao = new DonationDao();
        this.bloodRequestDao = new BloodRequestDao();
    }

    public AdminService(AdminDao adminDao, DonorDao donorDao, RecipientDao recipientDao,
                        InventoryDao inventoryDao, DonationDao donationDao, BloodRequestDao bloodRequestDao) {
        this.adminDao = adminDao;
        this.donorDao = donorDao;
        this.recipientDao = recipientDao;
        this.inventoryDao = inventoryDao;
        this.donationDao = donationDao;
        this.bloodRequestDao = bloodRequestDao;
    }

    /**
     * Authenticates an administrator.
     * Never discloses whether a username exists in error messages.
     */
    public Admin authenticate(String username, String password) {
        if (ValidationUtil.isBlank(username) || ValidationUtil.isBlank(password)) {
            return null;
        }

        Admin admin = adminDao.findByUsername(username.trim());
        if (admin == null) {
            // Perform dummy constant-time verification to mitigate timing attacks
            PasswordHasher.verifyPassword("dummy_pass", "0000000000000000000000000000000000000000000000000000000000000000", "00000000000000000000000000000000");
            return null;
        }

        boolean valid = PasswordHasher.verifyPassword(password, admin.getPasswordHash(), admin.getSalt());
        if (valid) {
            logger.info("Admin login successful for username: {}", username);
            return admin;
        } else {
            logger.warn("Admin login failed: Invalid credentials for username: {}", username);
            return null;
        }
    }

    public Admin getAdminById(int adminId) {
        return adminDao.findById(adminId);
    }

    public boolean changePassword(int adminId, String currentPassword, String newPassword) {
        if (ValidationUtil.isBlank(currentPassword) || ValidationUtil.isBlank(newPassword)) {
            throw new IllegalArgumentException("Passwords cannot be empty");
        }
        if (newPassword.length() < 8) {
            throw new IllegalArgumentException("New password must be at least 8 characters long");
        }

        Admin admin = adminDao.findById(adminId);
        if (admin == null) {
            return false;
        }

        if (!PasswordHasher.verifyPassword(currentPassword, admin.getPasswordHash(), admin.getSalt())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        String newSalt = PasswordHasher.generateSalt();
        String newHash = PasswordHasher.hashPassword(newPassword, newSalt);
        return adminDao.updatePassword(adminId, newHash, newSalt);
    }

    /**
     * Gathers all real-time metrics and recent activities for the Admin Dashboard.
     */
    public DashboardStats getDashboardStats() {
        DashboardStats stats = new DashboardStats();
        stats.setTotalDonors(donorDao.countAll());
        stats.setTotalRecipients(recipientDao.countAll());
        stats.setTotalAvailableUnits(inventoryDao.getTotalAvailableUnits());
        stats.setTotalDonations(donationDao.countAll());
        stats.setPendingRequests(bloodRequestDao.getPendingCount());
        stats.setLowStockCount(inventoryDao.getLowStockCount());

        stats.setInventoryOverview(inventoryDao.getAllInventory());
        stats.setRecentDonors(donorDao.findRecent(5));
        stats.setRecentDonations(donationDao.findRecent(5));
        stats.setRecentRequests(bloodRequestDao.findRecent(5));

        return stats;
    }
}
