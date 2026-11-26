package com.intellihire.dao;

import com.intellihire.exception.DatabaseException;
import com.intellihire.model.AuditLog;
import com.intellihire.util.DatabaseConnectionManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for System Audit Logs.
 */
public class AuditLogDAO {

    public void logAction(AuditLog log) {
        String sql = "INSERT INTO audit_logs (actor_user_id, action_type, entity_type, entity_id, action_details) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (log.getActorUserId() != null) {
                stmt.setInt(1, log.getActorUserId());
            } else {
                stmt.setNull(1, Types.INTEGER);
            }
            stmt.setString(2, log.getActionType());
            stmt.setString(3, log.getEntityType());
            if (log.getEntityId() != null) {
                stmt.setInt(4, log.getEntityId());
            } else {
                stmt.setNull(4, Types.INTEGER);
            }
            stmt.setString(5, log.getActionDetails());
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[AuditLogDAO] Failed to record audit log: " + e.getMessage());
        }
    }

    public List<AuditLog> getRecentLogs(int limit) {
        List<AuditLog> list = new ArrayList<>();
        String sql = "SELECT al.*, u.full_name AS actor_name " +
                     "FROM audit_logs al " +
                     "LEFT JOIN users u ON al.actor_user_id = u.user_id " +
                     "ORDER BY al.created_at DESC LIMIT ?";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, limit > 0 ? limit : 50);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    AuditLog log = new AuditLog();
                    log.setAuditId(rs.getInt("audit_id"));
                    log.setActorUserId((Integer) rs.getObject("actor_user_id"));
                    log.setActorName(rs.getString("actor_name"));
                    log.setActionType(rs.getString("action_type"));
                    log.setEntityType(rs.getString("entity_type"));
                    log.setEntityId((Integer) rs.getObject("entity_id"));
                    log.setActionDetails(rs.getString("action_details"));
                    log.setCreatedAt(rs.getTimestamp("created_at"));
                    list.add(log);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch audit logs: " + e.getMessage(), e);
        }
        return list;
    }
}
