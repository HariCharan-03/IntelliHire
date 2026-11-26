package com.intellihire.model;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Job listing entity created and managed by recruiters.
 */
public class Job {
    private int jobId;
    private int recruiterId;
    private String title;
    private String companyName;
    private String description;
    private String location;
    private String employmentType; // FULL_TIME, PART_TIME, INTERNSHIP, CONTRACT
    private String experienceLevel; // ENTRY, MID, SENIOR
    private Date deadline;
    private int openings;
    private String jobStatus; // ACTIVE, CLOSED, ARCHIVED
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private List<JobRequiredSkill> requiredSkills = new ArrayList<>();

    public Job() {
        this.employmentType = "FULL_TIME";
        this.experienceLevel = "ENTRY";
        this.openings = 1;
        this.jobStatus = "ACTIVE";
    }

    public Job(int jobId, int recruiterId, String title, String companyName, String description,
               String location, String employmentType, String experienceLevel, Date deadline,
               int openings, String jobStatus) {
        this.jobId = jobId;
        this.recruiterId = recruiterId;
        this.title = title;
        this.companyName = companyName;
        this.description = description;
        this.location = location;
        this.employmentType = employmentType;
        this.experienceLevel = experienceLevel;
        this.deadline = deadline;
        this.openings = openings;
        this.jobStatus = jobStatus;
    }

    public int getJobId() {
        return jobId;
    }

    public void setJobId(int jobId) {
        this.jobId = jobId;
    }

    public int getRecruiterId() {
        return recruiterId;
    }

    public void setRecruiterId(int recruiterId) {
        this.recruiterId = recruiterId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getEmploymentType() {
        return employmentType;
    }

    public void setEmploymentType(String employmentType) {
        this.employmentType = employmentType;
    }

    public String getExperienceLevel() {
        return experienceLevel;
    }

    public void setExperienceLevel(String experienceLevel) {
        this.experienceLevel = experienceLevel;
    }

    public Date getDeadline() {
        return deadline;
    }

    public void setDeadline(Date deadline) {
        this.deadline = deadline;
    }

    public int getOpenings() {
        return openings;
    }

    public void setOpenings(int openings) {
        this.openings = openings;
    }

    public String getJobStatus() {
        return jobStatus;
    }

    public void setJobStatus(String jobStatus) {
        this.jobStatus = jobStatus;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<JobRequiredSkill> getRequiredSkills() {
        return requiredSkills;
    }

    public void setRequiredSkills(List<JobRequiredSkill> requiredSkills) {
        this.requiredSkills = requiredSkills;
    }

    public boolean isActive() {
        return "ACTIVE".equalsIgnoreCase(jobStatus);
    }

    @Override
    public String toString() {
        return title + " at " + companyName;
    }
}
