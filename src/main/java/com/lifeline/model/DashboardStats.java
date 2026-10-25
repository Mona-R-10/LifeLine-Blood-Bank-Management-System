package com.lifeline.model;

import java.io.Serializable;
import java.util.List;

/**
 * Aggregated statistics and recent activities for the Admin Dashboard.
 */
public class DashboardStats implements Serializable {
    private static final long serialVersionUID = 1L;

    private int totalDonors;
    private int totalRecipients;
    private int totalAvailableUnits;
    private int totalDonations;
    private int pendingRequests;
    private int lowStockCount;

    private List<BloodInventory> inventoryOverview;
    private List<Donor> recentDonors;
    private List<Donation> recentDonations;
    private List<BloodRequest> recentRequests;

    public DashboardStats() {
    }

    public int getTotalDonors() {
        return totalDonors;
    }

    public void setTotalDonors(int totalDonors) {
        this.totalDonors = totalDonors;
    }

    public int getTotalRecipients() {
        return totalRecipients;
    }

    public void setTotalRecipients(int totalRecipients) {
        this.totalRecipients = totalRecipients;
    }

    public int getTotalAvailableUnits() {
        return totalAvailableUnits;
    }

    public void setTotalAvailableUnits(int totalAvailableUnits) {
        this.totalAvailableUnits = totalAvailableUnits;
    }

    public int getTotalDonations() {
        return totalDonations;
    }

    public void setTotalDonations(int totalDonations) {
        this.totalDonations = totalDonations;
    }

    public int getPendingRequests() {
        return pendingRequests;
    }

    public void setPendingRequests(int pendingRequests) {
        this.pendingRequests = pendingRequests;
    }

    public int getLowStockCount() {
        return lowStockCount;
    }

    public void setLowStockCount(int lowStockCount) {
        this.lowStockCount = lowStockCount;
    }

    public List<BloodInventory> getInventoryOverview() {
        return inventoryOverview;
    }

    public void setInventoryOverview(List<BloodInventory> inventoryOverview) {
        this.inventoryOverview = inventoryOverview;
    }

    public List<Donor> getRecentDonors() {
        return recentDonors;
    }

    public void setRecentDonors(List<Donor> recentDonors) {
        this.recentDonors = recentDonors;
    }

    public List<Donation> getRecentDonations() {
        return recentDonations;
    }

    public void setRecentDonations(List<Donation> recentDonations) {
        this.recentDonations = recentDonations;
    }

    public List<BloodRequest> getRecentRequests() {
        return recentRequests;
    }

    public void setRecentRequests(List<BloodRequest> recentRequests) {
        this.recentRequests = recentRequests;
    }
}
