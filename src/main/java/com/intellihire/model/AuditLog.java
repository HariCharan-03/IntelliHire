package com.intellihire.model;

import java.sql.Timestamp;

/**
 * System audit log entity capturing security and management operations.
 */
public class AuditLog {
    private int auditId;
    private Integer actorUserId;
    private String actorName;
    private String actionType;
    private String entityType;
    private Integer entityId;
    private String actionDetails;
    private Timestamp createdAt;

    public AuditLog() {}

    public AuditLog(Integer actorUserId, String actionType, String entityType, Integer entityId, String actionDetails) {
        this.actorUserId = actorUserId;
        this.actionType = actionType;
        this.entityType = entityType;
        this.entityId = entityId;
        this.actionDetails = actionDetails;
    }

    public int getAuditId() {
        return auditId;
    }

    public void setAuditId(int auditId) {
        this.auditId = auditId;
    }

    public Integer getActorUserId() {
        return actorUserId;
    }

    public void setActorUserId(Integer actorUserId) {
        this.actorUserId = actorUserId;
    }

    public String getActorName() {
        return actorName;
    }

    public void setActorName(String actorName) {
        this.actorName = actorName;
    }

    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public Integer getEntityId() {
        return entityId;
    }

    public void setEntityId(Integer entityId) {
        this.entityId = entityId;
    }

    public String getActionDetails() {
        return actionDetails;
    }

    public void setActionDetails(String actionDetails) {
        this.actionDetails = actionDetails;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
