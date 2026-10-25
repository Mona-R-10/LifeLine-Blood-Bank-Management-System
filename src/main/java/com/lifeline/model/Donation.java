package com.lifeline.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Model class representing a blood donation record.
 */
public class Donation implements Serializable {
    private static final long serialVersionUID = 1L;

    private int donationId;
    private int donorId;
    private String donorName;  // Joined field for convenience
    private String donorPhone; // Joined field for convenience
    private String bloodGroup;
    private int unitsCollected;
    private LocalDate donationDate;
    private String status;        // APPROVED, PENDING, REJECTED, CANCELLED
    private String testedStatus;  // TESTED_SAFE, TESTING_PENDING, REJECTED_UNFIT
    private String notes;
    private String recordedBy;
    private LocalDateTime createdAt;

    public Donation() {
        this.unitsCollected = 1;
        this.status = "APPROVED";
        this.testedStatus = "TESTED_SAFE";
    }

    public int getDonationId() {
        return donationId;
    }

    public void setDonationId(int donationId) {
        this.donationId = donationId;
    }

    public int getDonorId() {
        return donorId;
    }

    public void setDonorId(int donorId) {
        this.donorId = donorId;
    }

    public String getDonorName() {
        return donorName;
    }

    public void setDonorName(String donorName) {
        this.donorName = donorName;
    }

    public String getDonorPhone() {
        return donorPhone;
    }

    public void setDonorPhone(String donorPhone) {
        this.donorPhone = donorPhone;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public int getUnitsCollected() {
        return unitsCollected;
    }

    public void setUnitsCollected(int unitsCollected) {
        this.unitsCollected = unitsCollected;
    }

    public LocalDate getDonationDate() {
        return donationDate;
    }

    public void setDonationDate(LocalDate donationDate) {
        this.donationDate = donationDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTestedStatus() {
        return testedStatus;
    }

    public void setTestedStatus(String testedStatus) {
        this.testedStatus = testedStatus;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getRecordedBy() {
        return recordedBy;
    }

    public void setRecordedBy(String recordedBy) {
        this.recordedBy = recordedBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
