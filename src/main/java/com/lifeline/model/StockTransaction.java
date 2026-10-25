package com.lifeline.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Model class representing an audit log entry for inventory movements and adjustments.
 */
public class StockTransaction implements Serializable {
    private static final long serialVersionUID = 1L;

    private int transactionId;
    private String bloodGroup;
    private String transactionType; // DONATION, ISSUE, ADJUSTMENT_ADD, ADJUSTMENT_REMOVE
    private int units;
    private int previousStock;
    private int newStock;
    private Integer referenceId;
    private String reason;
    private String performedBy;
    private LocalDateTime createdAt;

    public StockTransaction() {
    }

    public StockTransaction(String bloodGroup, String transactionType, int units, int previousStock,
                            int newStock, Integer referenceId, String reason, String performedBy) {
        this.bloodGroup = bloodGroup;
        this.transactionType = transactionType;
        this.units = units;
        this.previousStock = previousStock;
        this.newStock = newStock;
        this.referenceId = referenceId;
        this.reason = reason;
        this.performedBy = performedBy;
    }

    public int getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(int transactionId) {
        this.transactionId = transactionId;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public int getUnits() {
        return units;
    }

    public void setUnits(int units) {
        this.units = units;
    }

    public int getPreviousStock() {
        return previousStock;
    }

    public void setPreviousStock(int previousStock) {
        this.previousStock = previousStock;
    }

    public int getNewStock() {
        return newStock;
    }

    public void setNewStock(int newStock) {
        this.newStock = newStock;
    }

    public Integer getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(Integer referenceId) {
        this.referenceId = referenceId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getPerformedBy() {
        return performedBy;
    }

    public void setPerformedBy(String performedBy) {
        this.performedBy = performedBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
