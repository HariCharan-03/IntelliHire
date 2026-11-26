package com.intellihire.dao;

import com.intellihire.exception.DatabaseException;
import com.intellihire.model.Resume;
import com.intellihire.util.DatabaseConnectionManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Data Access Object for student resumes.
 */
public class ResumeDAO {

    public Resume createResume(Resume resume) {
        String sql = "INSERT INTO resumes (student_id, original_filename, storage_path, extracted_text, processing_status) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, resume.getStudentId());
            stmt.setString(2, resume.getOriginalFilename());
            stmt.setString(3, resume.getStoragePath());
            stmt.setString(4, resume.getExtractedText());
            stmt.setString(5, resume.getProcessingStatus());

            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    resume.setResumeId(keys.getInt(1));
                }
            }
            return resume;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to save resume record: " + e.getMessage(), e);
        }
    }

    public Resume findLatestByStudentId(int studentId) {
        String sql = "SELECT * FROM resumes WHERE student_id = ? ORDER BY uploaded_at DESC LIMIT 1";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Resume r = new Resume();
                    r.setResumeId(rs.getInt("resume_id"));
                    r.setStudentId(rs.getInt("student_id"));
                    r.setOriginalFilename(rs.getString("original_filename"));
                    r.setStoragePath(rs.getString("storage_path"));
                    r.setExtractedText(rs.getString("extracted_text"));
                    r.setUploadedAt(rs.getTimestamp("uploaded_at"));
                    r.setProcessingStatus(rs.getString("processing_status"));
                    return r;
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find latest resume: " + e.getMessage(), e);
        }
        return null;
    }

    public void updateExtractedText(int resumeId, String text, String status) {
        String sql = "UPDATE resumes SET extracted_text = ?, processing_status = ? WHERE resume_id = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, text);
            stmt.setString(2, status);
            stmt.setInt(3, resumeId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update resume extraction result: " + e.getMessage(), e);
        }
    }
}
