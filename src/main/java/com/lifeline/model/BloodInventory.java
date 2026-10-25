package com.lifeline.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Model class representing real-time blood stock for a specific blood group.
 */
public class BloodInventory implements Serializable {
    private static final long serialVersionUID = 1L;

    private String bloodGroup;
    private int availableUnits;
    private int reservedUnits;
    private int issuedUnits;
    private int lowStockThreshold;
    private LocalDateTime lastUpdated;

    public BloodInventory() {
    }

    public BloodInventory(String bloodGroup, int availableUnits, int reservedUnits, int issuedUnits, int lowStockThreshold) {
        this.bloodGroup = bloodGroup;
        this.availableUnits = availableUnits;
        this.reservedUnits = reservedUnits;
        this.issuedUnits = issuedUnits;
        this.lowStockThreshold = lowStockThreshold;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public int getAvailableUnits() {
        return availableUnits;
    }

    public void setAvailableUnits(int availableUnits) {
        this.availableUnits = availableUnits;
    }

    public int getReservedUnits() {
        return reservedUnits;
    }

    public void setReservedUnits(int reservedUnits) {
        this.reservedUnits = reservedUnits;
    }

    public int getIssuedUnits() {
        return issuedUnits;
    }

    public void setIssuedUnits(int issuedUnits) {
        this.issuedUnits = issuedUnits;
    }

    public int getLowStockThreshold() {
        return lowStockThreshold;
    }

    public void setLowStockThreshold(int lowStockThreshold) {
        this.lowStockThreshold = lowStockThreshold;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public boolean isLowStock() {
        return availableUnits <= lowStockThreshold;
    }

    public boolean isCritical() {
        return availableUnits == 0;
    }

    public int getTotalTrackedUnits() {
        return availableUnits + reservedUnits;
    }
}
