package com.intellihire.dao;

import com.intellihire.exception.DatabaseException;
import com.intellihire.model.StudentProfile;
import com.intellihire.util.DatabaseConnectionManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Student Profiles.
 */
public class StudentProfileDAO {

    public StudentProfile createProfile(StudentProfile profile) {
        String sql = "INSERT INTO student_profiles (user_id, phone, education, graduation_year, experience_summary, profile_summary) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, profile.getUserId());
            stmt.setString(2, profile.getPhone());
            stmt.setString(3, profile.getEducation());
            stmt.setInt(4, profile.getGraduationYear());
            stmt.setString(5, profile.getExperienceSummary());
            stmt.setString(6, profile.getProfileSummary());

            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    profile.setStudentId(keys.getInt(1));
                }
            }
            return profile;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create student profile: " + e.getMessage(), e);
        }
    }

    public StudentProfile findByUserId(int userId) {
        String sql = "SELECT sp.*, u.full_name, u.email " +
                     "FROM student_profiles sp " +
                     "JOIN users u ON sp.user_id = u.user_id " +
                     "WHERE sp.user_id = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapProfile(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find student profile: " + e.getMessage(), e);
        }
        return null;
    }

    public StudentProfile findById(int studentId) {
        String sql = "SELECT sp.*, u.full_name, u.email " +
                     "FROM student_profiles sp " +
                     "JOIN users u ON sp.user_id = u.user_id " +
                     "WHERE sp.student_id = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapProfile(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find student profile by ID: " + e.getMessage(), e);
        }
        return null;
    }

    public void updateProfile(StudentProfile profile) {
        String sql = "UPDATE student_profiles SET phone = ?, education = ?, graduation_year = ?, " +
                     "experience_summary = ?, profile_summary = ? WHERE student_id = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, profile.getPhone());
            stmt.setString(2, profile.getEducation());
            stmt.setInt(3, profile.getGraduationYear());
            stmt.setString(4, profile.getExperienceSummary());
            stmt.setString(5, profile.getProfileSummary());
            stmt.setInt(6, profile.getStudentId());

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update student profile: " + e.getMessage(), e);
        }
    }

    public List<StudentProfile> findAllProfiles() {
        List<StudentProfile> list = new ArrayList<>();
        String sql = "SELECT sp.*, u.full_name, u.email " +
                     "FROM student_profiles sp " +
                     "JOIN users u ON sp.user_id = u.user_id " +
                     "ORDER BY sp.student_id ASC";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapProfile(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list student profiles: " + e.getMessage(), e);
        }
        return list;
    }

    private StudentProfile mapProfile(ResultSet rs) throws SQLException {
        StudentProfile sp = new StudentProfile();
        sp.setStudentId(rs.getInt("student_id"));
        sp.setUserId(rs.getInt("user_id"));
        sp.setPhone(rs.getString("phone"));
        sp.setEducation(rs.getString("education"));
        sp.setGraduationYear(rs.getInt("graduation_year"));
        sp.setExperienceSummary(rs.getString("experience_summary"));
        sp.setProfileSummary(rs.getString("profile_summary"));
        sp.setCreatedAt(rs.getTimestamp("created_at"));
        sp.setUpdatedAt(rs.getTimestamp("updated_at"));
        sp.setFullName(rs.getString("full_name"));
        sp.setEmail(rs.getString("email"));
        return sp;
    }
}
