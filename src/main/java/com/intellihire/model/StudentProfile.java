package com.intellihire.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Student profile details and associated skills/resume metadata.
 */
public class StudentProfile {
    private int studentId;
    private int userId;
    private String fullName;
    private String email;
    private String phone;
    private String education;
    private int graduationYear;
    private String experienceSummary;
    private String profileSummary;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private List<StudentSkill> skills = new ArrayList<>();

    public StudentProfile() {}

    public StudentProfile(int studentId, int userId, String phone, String education, int graduationYear,
                          String experienceSummary, String profileSummary) {
        this.studentId = studentId;
        this.userId = userId;
        this.phone = phone;
        this.education = education;
        this.graduationYear = graduationYear;
        this.experienceSummary = experienceSummary;
        this.profileSummary = profileSummary;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEducation() {
        return education;
    }

    public void setEducation(String education) {
        this.education = education;
    }

    public int getGraduationYear() {
        return graduationYear;
    }

    public void setGraduationYear(int graduationYear) {
        this.graduationYear = graduationYear;
    }

    public String getExperienceSummary() {
        return experienceSummary;
    }

    public void setExperienceSummary(String experienceSummary) {
        this.experienceSummary = experienceSummary;
    }

    public String getProfileSummary() {
        return profileSummary;
    }

    public void setProfileSummary(String profileSummary) {
        this.profileSummary = profileSummary;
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

    public List<StudentSkill> getSkills() {
        return skills;
    }

    public void setSkills(List<StudentSkill> skills) {
        this.skills = skills;
    }
}
