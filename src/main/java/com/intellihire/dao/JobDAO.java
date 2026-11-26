package com.intellihire.dao;

import com.intellihire.exception.DatabaseException;
import com.intellihire.model.Job;
import com.intellihire.model.JobRequiredSkill;
import com.intellihire.util.DatabaseConnectionManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Jobs and Job Required Skills with transaction support.
 */
public class JobDAO {

    public Job createJob(Job job, List<JobRequiredSkill> requiredSkills) {
        String jobSql = "INSERT INTO jobs (recruiter_id, title, company_name, description, location, " +
                        "employment_type, experience_level, deadline, openings, job_status) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String skillSql = "INSERT INTO job_required_skills (job_id, skill_id, importance_weight, is_mandatory) " +
                          "VALUES (?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DatabaseConnectionManager.getConnection();
            conn.setAutoCommit(false); // Begin Transaction

            // 1. Insert Job
            try (PreparedStatement stmt = conn.prepareStatement(jobSql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, job.getRecruiterId());
                stmt.setString(2, job.getTitle());
                stmt.setString(3, job.getCompanyName());
                stmt.setString(4, job.getDescription());
                stmt.setString(5, job.getLocation());
                stmt.setString(6, job.getEmploymentType());
                stmt.setString(7, job.getExperienceLevel());
                stmt.setDate(8, job.getDeadline());
                stmt.setInt(9, job.getOpenings());
                stmt.setString(10, job.getJobStatus() != null ? job.getJobStatus() : "ACTIVE");

                stmt.executeUpdate();
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        job.setJobId(keys.getInt(1));
                    }
                }
            }

            // 2. Insert Required Skills
            if (requiredSkills != null && !requiredSkills.isEmpty()) {
                try (PreparedStatement skillStmt = conn.prepareStatement(skillSql)) {
                    for (JobRequiredSkill jrs : requiredSkills) {
                        skillStmt.setInt(1, job.getJobId());
                        skillStmt.setInt(2, jrs.getSkillId());
                        skillStmt.setDouble(3, jrs.getImportanceWeight() > 0 ? jrs.getImportanceWeight() : 1.0);
                        skillStmt.setBoolean(4, jrs.isMandatory());
                        skillStmt.addBatch();
                    }
                    skillStmt.executeBatch();
                }
            }

            conn.commit(); // Commit Transaction
            job.setRequiredSkills(requiredSkills);
            return job;
        } catch (SQLException e) {
            DatabaseConnectionManager.rollbackQuietly(conn);
            throw new DatabaseException("Failed to create job listing: " + e.getMessage(), e);
        } finally {
            DatabaseConnectionManager.resetAutoCommitQuietly(conn);
            if (conn != null) {
                try { conn.close(); } catch (SQLException ignored) {}
            }
        }
    }

    public void updateJob(Job job, List<JobRequiredSkill> requiredSkills) {
        String jobSql = "UPDATE jobs SET title = ?, company_name = ?, description = ?, location = ?, " +
                        "employment_type = ?, experience_level = ?, deadline = ?, openings = ?, job_status = ? " +
                        "WHERE job_id = ? AND recruiter_id = ?";
        String delSkillsSql = "DELETE FROM job_required_skills WHERE job_id = ?";
        String insSkillsSql = "INSERT INTO job_required_skills (job_id, skill_id, importance_weight, is_mandatory) " +
                              "VALUES (?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DatabaseConnectionManager.getConnection();
            conn.setAutoCommit(false); // Begin Transaction

            // 1. Update Job details
            try (PreparedStatement stmt = conn.prepareStatement(jobSql)) {
                stmt.setString(1, job.getTitle());
                stmt.setString(2, job.getCompanyName());
                stmt.setString(3, job.getDescription());
                stmt.setString(4, job.getLocation());
                stmt.setString(5, job.getEmploymentType());
                stmt.setString(6, job.getExperienceLevel());
                stmt.setDate(7, job.getDeadline());
                stmt.setInt(8, job.getOpenings());
                stmt.setString(9, job.getJobStatus());
                stmt.setInt(10, job.getJobId());
                stmt.setInt(11, job.getRecruiterId());

                int affected = stmt.executeUpdate();
                if (affected == 0) {
                    throw new DatabaseException("Job not found or unauthorized to update.");
                }
            }

            // 2. Re-sync required skills
            try (PreparedStatement delStmt = conn.prepareStatement(delSkillsSql)) {
                delStmt.setInt(1, job.getJobId());
                delStmt.executeUpdate();
            }

            if (requiredSkills != null && !requiredSkills.isEmpty()) {
                try (PreparedStatement insStmt = conn.prepareStatement(insSkillsSql)) {
                    for (JobRequiredSkill jrs : requiredSkills) {
                        insStmt.setInt(1, job.getJobId());
                        insStmt.setInt(2, jrs.getSkillId());
                        insStmt.setDouble(3, jrs.getImportanceWeight());
                        insStmt.setBoolean(4, jrs.isMandatory());
                        insStmt.addBatch();
                    }
                    insStmt.executeBatch();
                }
            }

            conn.commit();
        } catch (SQLException e) {
            DatabaseConnectionManager.rollbackQuietly(conn);
            throw new DatabaseException("Failed to update job: " + e.getMessage(), e);
        } finally {
            DatabaseConnectionManager.resetAutoCommitQuietly(conn);
            if (conn != null) {
                try { conn.close(); } catch (SQLException ignored) {}
            }
        }
    }

    public Job findById(int jobId) {
        String sql = "SELECT * FROM jobs WHERE job_id = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, jobId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Job job = mapJob(rs);
                    job.setRequiredSkills(getJobRequiredSkills(jobId));
                    return job;
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch job by ID: " + e.getMessage(), e);
        }
        return null;
    }

    public List<Job> findActiveJobs(String keyword, String location, String employmentType, String experienceLevel) {
        List<Job> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM jobs WHERE job_status = 'ACTIVE' ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (LOWER(title) LIKE ? OR LOWER(company_name) LIKE ? OR LOWER(description) LIKE ?) ");
            String kw = "%" + keyword.trim().toLowerCase() + "%";
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }
        if (location != null && !location.trim().isEmpty()) {
            sql.append("AND LOWER(location) LIKE ? ");
            params.add("%" + location.trim().toLowerCase() + "%");
        }
        if (employmentType != null && !employmentType.trim().isEmpty() && !"ALL".equalsIgnoreCase(employmentType)) {
            sql.append("AND employment_type = ? ");
            params.add(employmentType.trim());
        }
        if (experienceLevel != null && !experienceLevel.trim().isEmpty() && !"ALL".equalsIgnoreCase(experienceLevel)) {
            sql.append("AND experience_level = ? ");
            params.add(experienceLevel.trim());
        }

        sql.append("ORDER BY created_at DESC");

        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Job j = mapJob(rs);
                    j.setRequiredSkills(getJobRequiredSkills(j.getJobId()));
                    list.add(j);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to search active jobs: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Job> findByRecruiterId(int recruiterId) {
        List<Job> list = new ArrayList<>();
        String sql = "SELECT * FROM jobs WHERE recruiter_id = ? ORDER BY created_at DESC";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, recruiterId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Job j = mapJob(rs);
                    j.setRequiredSkills(getJobRequiredSkills(j.getJobId()));
                    list.add(j);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch recruiter jobs: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Job> findAllJobsAdmin() {
        List<Job> list = new ArrayList<>();
        String sql = "SELECT * FROM jobs ORDER BY job_id DESC";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Job j = mapJob(rs);
                j.setRequiredSkills(getJobRequiredSkills(j.getJobId()));
                list.add(j);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch all jobs: " + e.getMessage(), e);
        }
        return list;
    }

    public void updateJobStatus(int jobId, String status) {
        String sql = "UPDATE jobs SET job_status = ? WHERE job_id = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status.toUpperCase());
            stmt.setInt(2, jobId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update job status: " + e.getMessage(), e);
        }
    }

    public List<JobRequiredSkill> getJobRequiredSkills(int jobId) {
        List<JobRequiredSkill> list = new ArrayList<>();
        String sql = "SELECT jrs.*, s.skill_name, s.normalized_skill_name, s.category " +
                     "FROM job_required_skills jrs " +
                     "JOIN skills s ON jrs.skill_id = s.skill_id " +
                     "WHERE jrs.job_id = ? " +
                     "ORDER BY jrs.importance_weight DESC, s.skill_name ASC";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, jobId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    JobRequiredSkill jrs = new JobRequiredSkill();
                    jrs.setJobId(rs.getInt("job_id"));
                    jrs.setSkillId(rs.getInt("skill_id"));
                    jrs.setImportanceWeight(rs.getDouble("importance_weight"));
                    jrs.setMandatory(rs.getBoolean("is_mandatory"));
                    jrs.setSkillName(rs.getString("skill_name"));
                    jrs.setNormalizedSkillName(rs.getString("normalized_skill_name"));
                    jrs.setCategory(rs.getString("category"));
                    list.add(jrs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch job required skills: " + e.getMessage(), e);
        }
        return list;
    }

    public int countActiveJobs() {
        String sql = "SELECT COUNT(*) FROM jobs WHERE job_status = 'ACTIVE'";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to count active jobs: " + e.getMessage(), e);
        }
        return 0;
    }

    private Job mapJob(ResultSet rs) throws SQLException {
        Job j = new Job();
        j.setJobId(rs.getInt("job_id"));
        j.setRecruiterId(rs.getInt("recruiter_id"));
        j.setTitle(rs.getString("title"));
        j.setCompanyName(rs.getString("company_name"));
        j.setDescription(rs.getString("description"));
        j.setLocation(rs.getString("location"));
        j.setEmploymentType(rs.getString("employment_type"));
        j.setExperienceLevel(rs.getString("experience_level"));
        j.setDeadline(rs.getDate("deadline"));
        j.setOpenings(rs.getInt("openings"));
        j.setJobStatus(rs.getString("job_status"));
        j.setCreatedAt(rs.getTimestamp("created_at"));
        j.setUpdatedAt(rs.getTimestamp("updated_at"));
        return j;
    }
}
