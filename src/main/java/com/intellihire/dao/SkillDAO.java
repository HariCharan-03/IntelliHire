package com.intellihire.dao;

import com.intellihire.exception.DatabaseException;
import com.intellihire.model.Skill;
import com.intellihire.model.StudentSkill;
import com.intellihire.util.DatabaseConnectionManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Master Skills Dictionary and Student Skills Mapping.
 */
public class SkillDAO {

    public List<Skill> findAllSkills() {
        List<Skill> list = new ArrayList<>();
        String sql = "SELECT skill_id, skill_name, normalized_skill_name, category FROM skills ORDER BY skill_name ASC";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(new Skill(
                    rs.getInt("skill_id"),
                    rs.getString("skill_name"),
                    rs.getString("normalized_skill_name"),
                    rs.getString("category")
                ));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch skills: " + e.getMessage(), e);
        }
        return list;
    }

    public Skill findByNormalizedName(String normalizedName) {
        String sql = "SELECT skill_id, skill_name, normalized_skill_name, category FROM skills WHERE normalized_skill_name = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, normalizedName.trim().toLowerCase());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Skill(
                        rs.getInt("skill_id"),
                        rs.getString("skill_name"),
                        rs.getString("normalized_skill_name"),
                        rs.getString("category")
                    );
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find skill: " + e.getMessage(), e);
        }
        return null;
    }

    public Skill findOrCreateSkill(String skillName, String category) {
        String normalized = skillName.trim().toLowerCase();
        Skill existing = findByNormalizedName(normalized);
        if (existing != null) {
            return existing;
        }

        String sql = "INSERT INTO skills (skill_name, normalized_skill_name, category) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, skillName.trim());
            stmt.setString(2, normalized);
            stmt.setString(3, category != null ? category : "General");
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return new Skill(keys.getInt(1), skillName.trim(), normalized, category != null ? category : "General");
                }
            }
        } catch (SQLException e) {
            // Check again in case of race condition
            Skill fallback = findByNormalizedName(normalized);
            if (fallback != null) return fallback;
            throw new DatabaseException("Failed to insert new skill: " + e.getMessage(), e);
        }
        return null;
    }

    public List<StudentSkill> getStudentSkills(int studentId) {
        List<StudentSkill> list = new ArrayList<>();
        String sql = "SELECT ss.student_id, ss.skill_id, ss.source, ss.confidence, ss.created_at, " +
                     "s.skill_name, s.normalized_skill_name, s.category " +
                     "FROM student_skills ss " +
                     "JOIN skills s ON ss.skill_id = s.skill_id " +
                     "WHERE ss.student_id = ? " +
                     "ORDER BY s.skill_name ASC";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    StudentSkill ss = new StudentSkill();
                    ss.setStudentId(rs.getInt("student_id"));
                    ss.setSkillId(rs.getInt("skill_id"));
                    ss.setSource(rs.getString("source"));
                    ss.setConfidence(rs.getDouble("confidence"));
                    ss.setCreatedAt(rs.getTimestamp("created_at"));
                    ss.setSkillName(rs.getString("skill_name"));
                    ss.setNormalizedSkillName(rs.getString("normalized_skill_name"));
                    ss.setCategory(rs.getString("category"));
                    list.add(ss);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to get student skills: " + e.getMessage(), e);
        }
        return list;
    }

    public void saveStudentSkill(StudentSkill ss) {
        String sql = "INSERT INTO student_skills (student_id, skill_id, source, confidence) VALUES (?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE source = VALUES(source), confidence = VALUES(confidence)";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, ss.getStudentId());
            stmt.setInt(2, ss.getSkillId());
            stmt.setString(3, ss.getSource() != null ? ss.getSource() : "MANUAL");
            stmt.setDouble(4, ss.getConfidence() > 0 ? ss.getConfidence() : 1.0);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to save student skill: " + e.getMessage(), e);
        }
    }

    public void deleteStudentSkill(int studentId, int skillId) {
        String sql = "DELETE FROM student_skills WHERE student_id = ? AND skill_id = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);
            stmt.setInt(2, skillId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete student skill: " + e.getMessage(), e);
        }
    }

    public void clearStudentSkills(int studentId) {
        String sql = "DELETE FROM student_skills WHERE student_id = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to clear student skills: " + e.getMessage(), e);
        }
    }
}
