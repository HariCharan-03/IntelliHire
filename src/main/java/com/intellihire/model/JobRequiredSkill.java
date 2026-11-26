package com.intellihire.model;

/**
 * Required skill for a job with weight and mandatory flag.
 */
public class JobRequiredSkill {
    private int jobId;
    private int skillId;
    private String skillName;
    private String normalizedSkillName;
    private String category;
    private double importanceWeight; // e.g. 1.0 - 2.0
    private boolean isMandatory;

    public JobRequiredSkill() {
        this.importanceWeight = 1.0;
        this.isMandatory = true;
    }

    public JobRequiredSkill(int jobId, int skillId, double importanceWeight, boolean isMandatory) {
        this.jobId = jobId;
        this.skillId = skillId;
        this.importanceWeight = importanceWeight;
        this.isMandatory = isMandatory;
    }

    public int getJobId() {
        return jobId;
    }

    public void setJobId(int jobId) {
        this.jobId = jobId;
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

    public double getImportanceWeight() {
        return importanceWeight;
    }

    public void setImportanceWeight(double importanceWeight) {
        this.importanceWeight = importanceWeight;
    }

    public boolean isMandatory() {
        return isMandatory;
    }

    public void setMandatory(boolean mandatory) {
        isMandatory = mandatory;
    }

    @Override
    public String toString() {
        return skillName + (importanceWeight > 1.0 ? " (Weight: " + importanceWeight + ")" : "");
    }
}
