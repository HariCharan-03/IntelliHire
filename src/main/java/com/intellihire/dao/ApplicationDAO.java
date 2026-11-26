package com.intellihire.dao;

import com.intellihire.exception.DatabaseException;
import com.intellihire.model.Application;
import com.intellihire.model.ApplicationStatus;
import com.intellihire.model.ApplicationStatusHistory;
import com.intellihire.util.DatabaseConnectionManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Applications and Application Status History.
 * Implements strict transaction management for state transitions.
 */
public class ApplicationDAO {

    public Application createApplication(Application app, int changedByUserId) {
        String appSql = "INSERT INTO applications (student_id, job_id, match_score, application_status) " +
                        "VALUES (?, ?, ?, ?)";
        String histSql = "INSERT INTO application_status_history (application_id, previous_status, new_status, changed_by, notes) " +
                         "VALUES (?, NULL, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DatabaseConnectionManager.getConnection();
            conn.setAutoCommit(false); // Begin Transaction

            // 1. Insert Application
            try (PreparedStatement stmt = conn.prepareStatement(appSql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, app.getStudentId());
                stmt.setInt(2, app.getJobId());
                stmt.setDouble(3, app.getMatchScore());
                stmt.setString(4, app.getApplicationStatus().name());

                stmt.executeUpdate();
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        app.setApplicationId(keys.getInt(1));
                    }
                }
            }

            // 2. Insert initial status history record
            try (PreparedStatement histStmt = conn.prepareStatement(histSql)) {
                histStmt.setInt(1, app.getApplicationId());
                histStmt.setString(2, app.getApplicationStatus().name());
                histStmt.setInt(3, changedByUserId);
                histStmt.setString(4, "Application initially submitted by candidate.");
                histStmt.executeUpdate();
            }

            conn.commit(); // Commit Transaction
            return app;
        } catch (SQLException e) {
            DatabaseConnectionManager.rollbackQuietly(conn);
            if (e.getErrorCode() == 1062) { // Duplicate entry
                throw new DatabaseException("You have already applied for this job listing.", e);
            }
            throw new DatabaseException("Failed to submit application: " + e.getMessage(), e);
        } finally {
            DatabaseConnectionManager.resetAutoCommitQuietly(conn);
            if (conn != null) {
                try { conn.close(); } catch (SQLException ignored) {}
            }
        }
    }

    public boolean hasAlreadyApplied(int studentId, int jobId) {
        String sql = "SELECT 1 FROM applications WHERE student_id = ? AND job_id = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);
            stmt.setInt(2, jobId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to check existing application: " + e.getMessage(), e);
        }
    }

    public Application findById(int applicationId) {
        String sql = "SELECT a.*, j.title AS job_title, j.company_name, j.location AS job_location, " +
                     "u.full_name AS student_name, u.email AS student_email, sp.phone AS student_phone, sp.education AS student_education " +
                     "FROM applications a " +
                     "JOIN jobs j ON a.job_id = j.job_id " +
                     "JOIN student_profiles sp ON a.student_id = sp.student_id " +
                     "JOIN users u ON sp.user_id = u.user_id " +
                     "WHERE a.application_id = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, applicationId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapApplication(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find application by ID: " + e.getMessage(), e);
        }
        return null;
    }

    public List<Application> findByStudentId(int studentId) {
        List<Application> list = new ArrayList<>();
        String sql = "SELECT a.*, j.title AS job_title, j.company_name, j.location AS job_location, " +
                     "u.full_name AS student_name, u.email AS student_email, sp.phone AS student_phone, sp.education AS student_education " +
                     "FROM applications a " +
                     "JOIN jobs j ON a.job_id = j.job_id " +
                     "JOIN student_profiles sp ON a.student_id = sp.student_id " +
                     "JOIN users u ON sp.user_id = u.user_id " +
                     "WHERE a.student_id = ? " +
                     "ORDER BY a.applied_at DESC";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapApplication(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find student applications: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Application> findByJobId(int jobId) {
        List<Application> list = new ArrayList<>();
        String sql = "SELECT a.*, j.title AS job_title, j.company_name, j.location AS job_location, " +
                     "u.full_name AS student_name, u.email AS student_email, sp.phone AS student_phone, sp.education AS student_education " +
                     "FROM applications a " +
                     "JOIN jobs j ON a.job_id = j.job_id " +
                     "JOIN student_profiles sp ON a.student_id = sp.student_id " +
                     "JOIN users u ON sp.user_id = u.user_id " +
                     "WHERE a.job_id = ? " +
                     "ORDER BY a.match_score DESC, a.applied_at ASC";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, jobId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapApplication(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find applicants for job: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Application> findByRecruiterId(int recruiterId) {
        List<Application> list = new ArrayList<>();
        String sql = "SELECT a.*, j.title AS job_title, j.company_name, j.location AS job_location, " +
                     "u.full_name AS student_name, u.email AS student_email, sp.phone AS student_phone, sp.education AS student_education " +
                     "FROM applications a " +
                     "JOIN jobs j ON a.job_id = j.job_id " +
                     "JOIN student_profiles sp ON a.student_id = sp.student_id " +
                     "JOIN users u ON sp.user_id = u.user_id " +
                     "WHERE j.recruiter_id = ? " +
                     "ORDER BY a.match_score DESC, a.applied_at DESC";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, recruiterId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapApplication(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find recruiter applications: " + e.getMessage(), e);
        }
        return list;
    }

    /**
     * Atomically transitions application status and records history in a database transaction.
     */
    public void updateApplicationStatus(int applicationId, ApplicationStatus newStatus, int changedByUserId, String notes) {
        String fetchSql = "SELECT application_status FROM applications WHERE application_id = ?";
        String updateSql = "UPDATE applications SET application_status = ?, recruiter_notes = COALESCE(NULLIF(?, ''), recruiter_notes) WHERE application_id = ?";
        String histSql = "INSERT INTO application_status_history (application_id, previous_status, new_status, changed_by, notes) " +
                         "VALUES (?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DatabaseConnectionManager.getConnection();
            conn.setAutoCommit(false); // Begin Transaction

            // 1. Fetch current status
            String currentStatusStr = null;
            try (PreparedStatement stmt = conn.prepareStatement(fetchSql)) {
                stmt.setInt(1, applicationId);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        currentStatusStr = rs.getString(1);
                    } else {
                        throw new DatabaseException("Application #" + applicationId + " not found.");
                    }
                }
            }

            // 2. Update status
            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                updateStmt.setString(1, newStatus.name());
                updateStmt.setString(2, notes);
                updateStmt.setInt(3, applicationId);
                updateStmt.executeUpdate();
            }

            // 3. Insert history record
            try (PreparedStatement histStmt = conn.prepareStatement(histSql)) {
                histStmt.setInt(1, applicationId);
                histStmt.setString(2, currentStatusStr);
                histStmt.setString(3, newStatus.name());
                histStmt.setInt(4, changedByUserId);
                histStmt.setString(5, notes != null ? notes : "Status updated to " + newStatus.getDisplayName());
                histStmt.executeUpdate();
            }

            conn.commit(); // Commit Transaction
        } catch (SQLException e) {
            DatabaseConnectionManager.rollbackQuietly(conn);
            throw new DatabaseException("Failed to update application status: " + e.getMessage(), e);
        } finally {
            DatabaseConnectionManager.resetAutoCommitQuietly(conn);
            if (conn != null) {
                try { conn.close(); } catch (SQLException ignored) {}
            }
        }
    }

    /**
     * Atomically schedules an interview with date, time, location, and records history.
     */
    public void scheduleInterview(int applicationId, java.sql.Timestamp interviewTime,
                                  String location, int changedByUserId, String notes) {
        String fetchSql = "SELECT application_status FROM applications WHERE application_id = ?";
        String updateSql = "UPDATE applications SET application_status = 'INTERVIEW', interview_time = ?, " +
                           "interview_location = ?, recruiter_notes = COALESCE(NULLIF(?, ''), recruiter_notes) WHERE application_id = ?";
        String histSql = "INSERT INTO application_status_history (application_id, previous_status, new_status, changed_by, notes) " +
                         "VALUES (?, ?, 'INTERVIEW', ?, ?)";

        Connection conn = null;
        try {
            conn = DatabaseConnectionManager.getConnection();
            conn.setAutoCommit(false); // Begin Transaction

            // 1. Fetch current status
            String currentStatusStr = null;
            try (PreparedStatement stmt = conn.prepareStatement(fetchSql)) {
                stmt.setInt(1, applicationId);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        currentStatusStr = rs.getString(1);
                    } else {
                        throw new DatabaseException("Application #" + applicationId + " not found.");
                    }
                }
            }

            // 2. Update status and interview details
            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                updateStmt.setTimestamp(1, interviewTime);
                updateStmt.setString(2, location);
                updateStmt.setString(3, notes);
                updateStmt.setInt(4, applicationId);
                updateStmt.executeUpdate();
            }

            // 3. Insert history record
            try (PreparedStatement histStmt = conn.prepareStatement(histSql)) {
                histStmt.setInt(1, applicationId);
                histStmt.setString(2, currentStatusStr);
                histStmt.setInt(3, changedByUserId);
                String histNotes = "Interview scheduled for " + (interviewTime != null ? interviewTime.toString() : "TBD");
                if (location != null && !location.isEmpty()) {
                    histNotes += " (" + location + ")";
                }
                histStmt.setString(4, histNotes);
                histStmt.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            DatabaseConnectionManager.rollbackQuietly(conn);
            throw new DatabaseException("Failed to schedule interview: " + e.getMessage(), e);
        } finally {
            DatabaseConnectionManager.resetAutoCommitQuietly(conn);
            if (conn != null) {
                try { conn.close(); } catch (SQLException ignored) {}
            }
        }
    }

    /**
     * Updates recruiter evaluation notes for an application.
     */
    public void updateRecruiterNotes(int applicationId, String notes) {
        String sql = "UPDATE applications SET recruiter_notes = ? WHERE application_id = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, notes);
            stmt.setInt(2, applicationId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update recruiter notes: " + e.getMessage(), e);
        }
    }

    public List<ApplicationStatusHistory> getStatusHistory(int applicationId) {
        List<ApplicationStatusHistory> list = new ArrayList<>();
        String sql = "SELECT ash.*, u.full_name AS changed_by_name " +
                     "FROM application_status_history ash " +
                     "LEFT JOIN users u ON ash.changed_by = u.user_id " +
                     "WHERE ash.application_id = ? " +
                     "ORDER BY ash.changed_at ASC";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, applicationId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ApplicationStatusHistory h = new ApplicationStatusHistory();
                    h.setHistoryId(rs.getInt("history_id"));
                    h.setApplicationId(rs.getInt("application_id"));
                    h.setPreviousStatus(rs.getString("previous_status"));
                    h.setNewStatus(rs.getString("new_status"));
                    h.setChangedBy((Integer) rs.getObject("changed_by"));
                    h.setChangedByName(rs.getString("changed_by_name"));
                    h.setChangedAt(rs.getTimestamp("changed_at"));
                    h.setNotes(rs.getString("notes"));
                    list.add(h);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch application history: " + e.getMessage(), e);
        }
        return list;
    }

    public int countByStatus(ApplicationStatus status) {
        String sql = "SELECT COUNT(*) FROM applications WHERE application_status = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status.name());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to count applications: " + e.getMessage(), e);
        }
        return 0;
    }

    public int countTotalApplications() {
        String sql = "SELECT COUNT(*) FROM applications";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to count all applications: " + e.getMessage(), e);
        }
        return 0;
    }

    private Application mapApplication(ResultSet rs) throws SQLException {
        Application a = new Application();
        a.setApplicationId(rs.getInt("application_id"));
        a.setStudentId(rs.getInt("student_id"));
        a.setJobId(rs.getInt("job_id"));
        a.setMatchScore(rs.getDouble("match_score"));
        a.setApplicationStatus(ApplicationStatus.fromString(rs.getString("application_status")));
        a.setAppliedAt(rs.getTimestamp("applied_at"));
        a.setUpdatedAt(rs.getTimestamp("updated_at"));
        try {
            a.setInterviewTime(rs.getTimestamp("interview_time"));
            a.setInterviewLocation(rs.getString("interview_location"));
        } catch (SQLException ignored) {}
        a.setRecruiterNotes(rs.getString("recruiter_notes"));

        a.setJobTitle(rs.getString("job_title"));
        a.setCompanyName(rs.getString("company_name"));
        a.setJobLocation(rs.getString("job_location"));
        a.setStudentName(rs.getString("student_name"));
        a.setStudentEmail(rs.getString("student_email"));
        a.setStudentPhone(rs.getString("student_phone"));
        a.setStudentEducation(rs.getString("student_education"));
        return a;
    }
}
