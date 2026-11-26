package com.intellihire.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Result data object computed by the deterministic Job Matching Engine and Skill Gap Analyzer.
 */
public class MatchResult {
    private int jobId;
    private int studentId;
    private double basicMatchScore;    // (Matched Required / Total Required) * 100
    private double weightedMatchScore; // (Sum matched weights / Sum total weights) * 100
    private int totalRequiredSkills;
    private int totalMatchedSkills;

    private List<String> matchedSkills = new ArrayList<>();
    private List<String> missingSkills = new ArrayList<>();
    private List<String> additionalCandidateSkills = new ArrayList<>();
    private List<String> learningRecommendations = new ArrayList<>();
    private String explanation;

    public MatchResult() {}

    public int getJobId() {
        return jobId;
    }

    public void setJobId(int jobId) {
        this.jobId = jobId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public double getBasicMatchScore() {
        return basicMatchScore;
    }

    public void setBasicMatchScore(double basicMatchScore) {
        this.basicMatchScore = basicMatchScore;
    }

    public double getWeightedMatchScore() {
        return weightedMatchScore;
    }

    public void setWeightedMatchScore(double weightedMatchScore) {
        this.weightedMatchScore = weightedMatchScore;
    }

    public int getTotalRequiredSkills() {
        return totalRequiredSkills;
    }

    public void setTotalRequiredSkills(int totalRequiredSkills) {
        this.totalRequiredSkills = totalRequiredSkills;
    }

    public int getTotalMatchedSkills() {
        return totalMatchedSkills;
    }

    public void setTotalMatchedSkills(int totalMatchedSkills) {
        this.totalMatchedSkills = totalMatchedSkills;
    }

    public List<String> getMatchedSkills() {
        return matchedSkills;
    }

    public void setMatchedSkills(List<String> matchedSkills) {
        this.matchedSkills = matchedSkills;
    }

    public List<String> getMissingSkills() {
        return missingSkills;
    }

    public void setMissingSkills(List<String> missingSkills) {
        this.missingSkills = missingSkills;
    }

    public List<String> getAdditionalCandidateSkills() {
        return additionalCandidateSkills;
    }

    public void setAdditionalCandidateSkills(List<String> additionalCandidateSkills) {
        this.additionalCandidateSkills = additionalCandidateSkills;
    }

    public List<String> getLearningRecommendations() {
        return learningRecommendations;
    }

    public void setLearningRecommendations(List<String> learningRecommendations) {
        this.learningRecommendations = learningRecommendations;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    /**
     * Primary score formatted for UI presentation.
     */
    public String getFormattedScore() {
        return String.format("%.1f%%", basicMatchScore);
    }

    public String getFormattedWeightedScore() {
        return String.format("%.1f%%", weightedMatchScore);
    }
}
