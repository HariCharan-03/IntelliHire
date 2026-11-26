package com.intellihire.dao;

import com.intellihire.exception.DatabaseException;
import com.intellihire.model.RecruiterProfile;
import com.intellihire.util.DatabaseConnectionManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Recruiter Profiles.
 */
public class RecruiterProfileDAO {

    public RecruiterProfile createProfile(RecruiterProfile profile) {
        String sql = "INSERT INTO recruiter_profiles (user_id, company_name, company_description, company_website, designation) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, profile.getUserId());
            stmt.setString(2, profile.getCompanyName());
            stmt.setString(3, profile.getCompanyDescription());
            stmt.setString(4, profile.getCompanyWebsite());
            stmt.setString(5, profile.getDesignation());

            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    profile.setRecruiterId(keys.getInt(1));
                }
            }
            return profile;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create recruiter profile: " + e.getMessage(), e);
        }
    }

    public RecruiterProfile findByUserId(int userId) {
        String sql = "SELECT rp.*, u.full_name, u.email " +
                     "FROM recruiter_profiles rp " +
                     "JOIN users u ON rp.user_id = u.user_id " +
                     "WHERE rp.user_id = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapProfile(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find recruiter profile: " + e.getMessage(), e);
        }
        return null;
    }

    public RecruiterProfile findById(int recruiterId) {
        String sql = "SELECT rp.*, u.full_name, u.email " +
                     "FROM recruiter_profiles rp " +
                     "JOIN users u ON rp.user_id = u.user_id " +
                     "WHERE rp.recruiter_id = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, recruiterId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapProfile(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find recruiter profile by ID: " + e.getMessage(), e);
        }
        return null;
    }

    public void updateProfile(RecruiterProfile profile) {
        String sql = "UPDATE recruiter_profiles SET company_name = ?, company_description = ?, " +
                     "company_website = ?, designation = ? WHERE recruiter_id = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, profile.getCompanyName());
            stmt.setString(2, profile.getCompanyDescription());
            stmt.setString(3, profile.getCompanyWebsite());
            stmt.setString(4, profile.getDesignation());
            stmt.setInt(5, profile.getRecruiterId());

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update recruiter profile: " + e.getMessage(), e);
        }
    }

    public List<RecruiterProfile> findAllRecruiters() {
        List<RecruiterProfile> list = new ArrayList<>();
        String sql = "SELECT rp.*, u.full_name, u.email " +
                     "FROM recruiter_profiles rp " +
                     "JOIN users u ON rp.user_id = u.user_id " +
                     "ORDER BY rp.recruiter_id ASC";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapProfile(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list recruiter profiles: " + e.getMessage(), e);
        }
        return list;
    }

    private RecruiterProfile mapProfile(ResultSet rs) throws SQLException {
        RecruiterProfile rp = new RecruiterProfile();
        rp.setRecruiterId(rs.getInt("recruiter_id"));
        rp.setUserId(rs.getInt("user_id"));
        rp.setCompanyName(rs.getString("company_name"));
        rp.setCompanyDescription(rs.getString("company_description"));
        rp.setCompanyWebsite(rs.getString("company_website"));
        rp.setDesignation(rs.getString("designation"));
        rp.setCreatedAt(rs.getTimestamp("created_at"));
        rp.setUpdatedAt(rs.getTimestamp("updated_at"));
        rp.setFullName(rs.getString("full_name"));
        rp.setEmail(rs.getString("email"));
        return rp;
    }
}
