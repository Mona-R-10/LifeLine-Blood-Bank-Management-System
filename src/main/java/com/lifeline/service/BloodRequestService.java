package com.lifeline.service;

import com.lifeline.dao.BloodIssueDao;
import com.lifeline.dao.BloodRequestDao;
import com.lifeline.dao.InventoryDao;
import com.lifeline.dao.RecipientDao;
import com.lifeline.dao.StockTransactionDao;
import com.lifeline.model.BloodInventory;
import com.lifeline.model.BloodIssue;
import com.lifeline.model.BloodRequest;
import com.lifeline.model.Recipient;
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
 * Service managing Blood Requests and Blood Issuance workflows.
 * Enforces atomic inventory reductions, row-level locking, and prevents duplicate or over-issuance.
 */
public class BloodRequestService {

    private static final Logger logger = LoggerFactory.getLogger(BloodRequestService.class);

    private final BloodRequestDao requestDao;
    private final RecipientDao recipientDao;
    private final InventoryDao inventoryDao;
    private final BloodIssueDao issueDao;
    private final StockTransactionDao stockTransactionDao;

    public BloodRequestService() {
        this.requestDao = new BloodRequestDao();
        this.recipientDao = new RecipientDao();
        this.inventoryDao = new InventoryDao();
        this.issueDao = new BloodIssueDao();
        this.stockTransactionDao = new StockTransactionDao();
    }

    public BloodRequestService(BloodRequestDao requestDao, RecipientDao recipientDao,
                               InventoryDao inventoryDao, BloodIssueDao issueDao,
                               StockTransactionDao stockTransactionDao) {
        this.requestDao = requestDao;
        this.recipientDao = recipientDao;
        this.inventoryDao = inventoryDao;
        this.issueDao = issueDao;
        this.stockTransactionDao = stockTransactionDao;
    }

    public void createRequest(BloodRequest request) {
        validateRequest(request);

        Recipient recipient = recipientDao.findById(request.getRecipientId());
        if (recipient == null) {
            throw new IllegalArgumentException("Recipient with ID " + request.getRecipientId() + " does not exist.");
        }

        boolean success = requestDao.insert(request);
        if (!success) {
            throw new IllegalStateException("Failed to save blood request.");
        }
        logger.info("Created blood request ID: {} for recipient ID: {}", request.getRequestId(), recipient.getRecipientId());
    }

    public void updateRequest(BloodRequest request) {
        if (request.getRequestId() <= 0) {
            throw new IllegalArgumentException("Invalid request ID.");
        }
        validateRequest(request);

        boolean success = requestDao.update(request);
        if (!success) {
            throw new IllegalStateException("Failed to update blood request (requests can only be edited while PENDING).");
        }
    }

    public void updateStatus(int requestId, String newStatus, String adminUser) {
        if (requestId <= 0) {
            throw new IllegalArgumentException("Invalid request ID.");
        }
        if (!"APPROVED".equalsIgnoreCase(newStatus) &&
            !"REJECTED".equalsIgnoreCase(newStatus) &&
            !"CANCELLED".equalsIgnoreCase(newStatus)) {
            throw new IllegalArgumentException("Invalid status transition: " + newStatus);
        }

        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            conn.setAutoCommit(false);

            BloodRequest req = requestDao.findByIdForUpdate(requestId, conn);
            if (req == null) {
                throw new IllegalArgumentException("Request ID " + requestId + " not found.");
            }
            if ("ISSUED".equalsIgnoreCase(req.getStatus())) {
                throw new IllegalStateException("Cannot change status of a request that has already been fully issued.");
            }

            requestDao.updateStatus(requestId, newStatus.toUpperCase(), adminUser, conn);
            conn.commit();
            logger.info("Request ID {} status changed to {} by {}", requestId, newStatus, adminUser);
        } catch (Exception e) {
            DatabaseUtil.rollback(conn);
            logger.error("Failed to update status for request ID {}", requestId, e);
            if (e instanceof RuntimeException re) throw re;
            throw new RuntimeException("Database error: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {}
                DatabaseUtil.close(conn);
            }
        }
    }

    /**
     * Issues blood units against a request within a single isolated database transaction.
     * Prevents over-issuing, negative stock, and duplicate simultaneous issues.
     */
    public void issueBlood(int requestId, int unitsToIssue, String issuedBy, String notes) {
        if (requestId <= 0) {
            throw new IllegalArgumentException("Invalid blood request ID.");
        }
        if (unitsToIssue <= 0) {
            throw new IllegalArgumentException("Units to issue must be greater than zero.");
        }
        if (ValidationUtil.isBlank(issuedBy)) {
            issuedBy = "Admin";
        }

        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            conn.setAutoCommit(false);

            // 1. Lock request row
            BloodRequest request = requestDao.findByIdForUpdate(requestId, conn);
            if (request == null) {
                throw new IllegalArgumentException("Blood request with ID " + requestId + " was not found.");
            }
            if ("REJECTED".equalsIgnoreCase(request.getStatus()) || "CANCELLED".equalsIgnoreCase(request.getStatus())) {
                throw new IllegalStateException("Cannot issue blood for a " + request.getStatus() + " request.");
            }
            if ("ISSUED".equalsIgnoreCase(request.getStatus())) {
                throw new IllegalStateException("This request has already been fully fulfilled and marked ISSUED.");
            }

            int remainingNeeded = request.getRemainingUnits();
            if (unitsToIssue > remainingNeeded) {
                throw new IllegalArgumentException(
                        String.format("Cannot issue %d units. Only %d units remaining for request ID %d.",
                                unitsToIssue, remainingNeeded, requestId)
                );
            }

            // 2. Lock inventory row for this blood group
            String bloodGroup = request.getBloodGroup();
            BloodInventory inventory = inventoryDao.getByBloodGroupForUpdate(bloodGroup, conn);
            if (inventory == null) {
                throw new IllegalStateException("Blood inventory record missing for blood group: " + bloodGroup);
            }

            if (inventory.getAvailableUnits() < unitsToIssue) {
                throw new IllegalStateException(
                        String.format("Insufficient stock for %s. Requested: %d, Available in bank: %d.",
                                bloodGroup, unitsToIssue, inventory.getAvailableUnits())
                );
            }

            int prevStock = inventory.getAvailableUnits();
            int newStock = prevStock - unitsToIssue;

            // 3. Atomically deduct inventory
            boolean stockReduced = inventoryDao.updateAvailableUnits(bloodGroup, -unitsToIssue, conn);
            if (!stockReduced) {
                throw new IllegalStateException("Failed to deduct inventory units.");
            }
            inventoryDao.incrementIssuedUnits(bloodGroup, unitsToIssue, conn);

            // 4. Create blood issue record
            BloodIssue issue = new BloodIssue();
            issue.setRequestId(requestId);
            issue.setBloodGroup(bloodGroup);
            issue.setUnitsIssued(unitsToIssue);
            issue.setIssuedBy(issuedBy.trim());
            issue.setNotes(notes != null ? notes.trim() : null);
            issueDao.insert(issue, conn);

            // 5. Create stock transaction audit entry
            String reason = String.format("Issued blood units for request ID %d (%s)", requestId, request.getHospitalName());
            StockTransaction tx = new StockTransaction(
                    bloodGroup, "ISSUE", -unitsToIssue, prevStock, newStock, issue.getIssueId(), reason, issuedBy.trim()
            );
            stockTransactionDao.insert(tx, conn);

            // 6. Update request's units_issued and status
            int updatedTotalIssued = request.getUnitsIssued() + unitsToIssue;
            String newStatus = (updatedTotalIssued >= request.getUnitsRequested()) ? "ISSUED" : "APPROVED";
            requestDao.updateUnitsIssued(requestId, updatedTotalIssued, newStatus, conn);

            conn.commit();
            logger.info("Issued {} units of {} for request ID {} by {}", unitsToIssue, bloodGroup, requestId, issuedBy);
        } catch (Exception e) {
            DatabaseUtil.rollback(conn);
            logger.error("Failed to issue blood for request ID {}", requestId, e);
            if (e instanceof RuntimeException re) throw re;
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

    public BloodRequest getRequestById(int requestId) {
        if (requestId <= 0) return null;
        return requestDao.findById(requestId);
    }

    public List<BloodRequest> listRequests(String search, String bloodGroup, String status, String priority, int page, int pageSize) {
        int limit = pageSize > 0 ? pageSize : 10;
        int offset = Math.max(0, (page - 1) * limit);
        return requestDao.findAll(search, bloodGroup, status, priority, offset, limit);
    }

    public int countRequests(String search, String bloodGroup, String status, String priority) {
        return requestDao.count(search, bloodGroup, status, priority);
    }

    public List<BloodIssue> getIssuesForRequest(int requestId) {
        if (requestId <= 0) return List.of();
        return issueDao.findByRequestId(requestId);
    }

    public List<BloodIssue> listAllIssues(String bloodGroup, LocalDate startDate, LocalDate endDate, int page, int pageSize) {
        int limit = pageSize > 0 ? pageSize : 15;
        int offset = Math.max(0, (page - 1) * limit);
        return issueDao.findAll(bloodGroup, startDate, endDate, offset, limit);
    }

    public int countAllIssues(String bloodGroup, LocalDate startDate, LocalDate endDate) {
        return issueDao.count(bloodGroup, startDate, endDate);
    }

    private void validateRequest(BloodRequest req) {
        if (req == null) {
            throw new IllegalArgumentException("Blood request cannot be empty.");
        }
        if (req.getRecipientId() <= 0) {
            throw new IllegalArgumentException("Valid recipient ID is required.");
        }
        if (!ValidationUtil.isValidBloodGroup(req.getBloodGroup())) {
            throw new IllegalArgumentException("Invalid blood group: " + req.getBloodGroup());
        }
        if (!ValidationUtil.isPositiveInt(req.getUnitsRequested())) {
            throw new IllegalArgumentException("Requested units must be greater than zero.");
        }
        if (req.getRequestDate() == null) {
            throw new IllegalArgumentException("Request date is required.");
        }
    }
}
