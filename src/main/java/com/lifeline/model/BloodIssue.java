package com.lifeline.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Model class representing a blood issuance event against a request.
 */
public class BloodIssue implements Serializable {
    private static final long serialVersionUID = 1L;

    private int issueId;
    private int requestId;
    private String recipientName; // Joined field
    private String bloodGroup;
    private int unitsIssued;
    private LocalDateTime issueDate;
    private String issuedBy;
    private String notes;

    public BloodIssue() {
    }

    public int getIssueId() {
        return issueId;
    }

    public void setIssueId(int issueId) {
        this.issueId = issueId;
    }

    public int getRequestId() {
        return requestId;
    }

    public void setRequestId(int requestId) {
        this.requestId = requestId;
    }

    public String getRecipientName() {
        return recipientName;
    }

    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public int getUnitsIssued() {
        return unitsIssued;
    }

    public void setUnitsIssued(int unitsIssued) {
        this.unitsIssued = unitsIssued;
    }

    public LocalDateTime getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(LocalDateTime issueDate) {
        this.issueDate = issueDate;
    }

    public String getIssuedBy() {
        return issuedBy;
    }

    public void setIssuedBy(String issuedBy) {
        this.issuedBy = issuedBy;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
