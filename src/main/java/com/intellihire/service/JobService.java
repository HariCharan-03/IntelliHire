package com.intellihire.service;

import com.intellihire.dao.AuditLogDAO;
import com.intellihire.dao.JobDAO;
import com.intellihire.exception.AuthorizationException;
import com.intellihire.exception.ValidationException;
import com.intellihire.model.AuditLog;
import com.intellihire.model.Job;
import com.intellihire.model.JobRequiredSkill;
import com.intellihire.util.ValidationUtil;

import java.util.List;

/**
 * Service managing job listing lifecycles, searches, and skill requirement associations.
 */
public class JobService {
    private final JobDAO jobDAO;
    private final AuditLogDAO auditLogDAO;

    public JobService() {
        this.jobDAO = new JobDAO();
        this.auditLogDAO = new AuditLogDAO();
    }

    public JobService(JobDAO jobDAO, AuditLogDAO auditLogDAO) {
        this.jobDAO = jobDAO;
        this.auditLogDAO = auditLogDAO;
    }

    public Job createJob(Job job, List<JobRequiredSkill> requiredSkills, int userId) throws ValidationException {
        ValidationUtil.validateNotEmpty(job.getTitle(), "Job Title");
        ValidationUtil.validateNotEmpty(job.getCompanyName(), "Company Name");
        ValidationUtil.validateNotEmpty(job.getDescription(), "Job Description");
        ValidationUtil.validateNotEmpty(job.getLocation(), "Location");
        ValidationUtil.validatePositiveNumber(job.getOpenings(), "Openings");

        Job created = jobDAO.createJob(job, requiredSkills);

        auditLogDAO.logAction(new AuditLog(
            userId, "CREATE_JOB", "JOB", created.getJobId(),
            "Created job listing: " + created.getTitle() + " at " + created.getCompanyName()
        ));

        return created;
    }

    public void updateJob(Job job, List<JobRequiredSkill> requiredSkills, int recruiterProfileId, int userId)
            throws ValidationException, AuthorizationException {

        ValidationUtil.validateNotEmpty(job.getTitle(), "Job Title");
        ValidationUtil.validateNotEmpty(job.getCompanyName(), "Company Name");
        ValidationUtil.validateNotEmpty(job.getDescription(), "Job Description");
        ValidationUtil.validateNotEmpty(job.getLocation(), "Location");
        ValidationUtil.validatePositiveNumber(job.getOpenings(), "Openings");

        Job existing = jobDAO.findById(job.getJobId());
        if (existing == null) {
            throw new ValidationException("Job #" + job.getJobId() + " not found.");
        }
        if (existing.getRecruiterId() != recruiterProfileId) {
            throw new AuthorizationException("You are not authorized to edit job listings belonging to another recruiter.");
        }

        job.setRecruiterId(recruiterProfileId);
        jobDAO.updateJob(job, requiredSkills);

        auditLogDAO.logAction(new AuditLog(
            userId, "UPDATE_JOB", "JOB", job.getJobId(),
            "Updated job listing: " + job.getTitle()
        ));
    }

    public void setJobStatus(int jobId, String status, int recruiterProfileId, int userId, boolean isAdmin)
            throws AuthorizationException {

        Job existing = jobDAO.findById(jobId);
        if (existing == null) {
            return;
        }

        if (!isAdmin && existing.getRecruiterId() != recruiterProfileId) {
            throw new AuthorizationException("You are not authorized to change the status of this job.");
        }

        jobDAO.updateJobStatus(jobId, status);
        auditLogDAO.logAction(new AuditLog(
            userId, "UPDATE_JOB_STATUS", "JOB", jobId,
            "Changed job status to " + status + " for job #" + jobId
        ));
    }

    public List<Job> searchActiveJobs(String keyword, String location, String employmentType, String experienceLevel) {
        return jobDAO.findActiveJobs(keyword, location, employmentType, experienceLevel);
    }

    public List<Job> getRecruiterJobs(int recruiterProfileId) {
        return jobDAO.findByRecruiterId(recruiterProfileId);
    }

    public List<Job> getAllJobsForAdmin() {
        return jobDAO.findAllJobsAdmin();
    }

    public Job getJobById(int jobId) {
        return jobDAO.findById(jobId);
    }
}
