package com.intellihire.model;

import java.sql.Timestamp;

/**
 * Association entity between a Student and a Skill.
 */
public class StudentSkill {
    private int studentId;
    private int skillId;
    private String skillName;
    private String normalizedSkillName;
    private String category;
    private String source; // "MANUAL" or "EXTRACTED"
    private double confidence; // e.g. 1.0 for manual, 0.85 for extracted
    private Timestamp createdAt;

    public StudentSkill() {
        this.source = "MANUAL";
        this.confidence = 1.0;
    }

    public StudentSkill(int studentId, int skillId, String source, double confidence) {
        this.studentId = studentId;
        this.skillId = skillId;
        this.source = source;
        this.confidence = confidence;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getSkillId() {
        return skillId;
    }

    public void setSkillId(int skillId) {
        this.skillId = skillId;
    }

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    public String getNormalizedSkillName() {
        return normalizedSkillName;
    }

    public void setNormalizedSkillName(String normalizedSkillName) {
        this.normalizedSkillName = normalizedSkillName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public double getConfidence() {
        return confidence;
    }

    public void setConfidence(double confidence) {
        this.confidence = confidence;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return skillName != null ? skillName : "Skill #" + skillId;
    }
}
