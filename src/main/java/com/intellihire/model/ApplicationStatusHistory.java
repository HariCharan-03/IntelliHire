package com.intellihire.model;

import java.sql.Timestamp;

/**
 * Audit tracking entity for application state changes.
 */
public class ApplicationStatusHistory {
    private int historyId;
    private int applicationId;
    private String previousStatus;
    private String newStatus;
    private Integer changedBy;
    private String changedByName;
    private Timestamp changedAt;
    private String notes;

    public ApplicationStatusHistory() {}

    public ApplicationStatusHistory(int historyId, int applicationId, String previousStatus,
                                  String newStatus, Integer changedBy, Timestamp changedAt, String notes) {
        this.historyId = historyId;
        this.applicationId = applicationId;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.changedBy = changedBy;
        this.changedAt = changedAt;
        this.notes = notes;
    }

    public int getHistoryId() {
        return historyId;
    }

    public void setHistoryId(int historyId) {
        this.historyId = historyId;
    }

    public int getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(int applicationId) {
        this.applicationId = applicationId;
    }

    public String getPreviousStatus() {
        return previousStatus;
    }

    public void setPreviousStatus(String previousStatus) {
        this.previousStatus = previousStatus;
    }

    public String getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(String newStatus) {
        this.newStatus = newStatus;
    }

    public Integer getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(Integer changedBy) {
        this.changedBy = changedBy;
    }

    public String getChangedByName() {
        return changedByName;
    }

    public void setChangedByName(String changedByName) {
        this.changedByName = changedByName;
    }

    public Timestamp getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(Timestamp changedAt) {
        this.changedAt = changedAt;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
