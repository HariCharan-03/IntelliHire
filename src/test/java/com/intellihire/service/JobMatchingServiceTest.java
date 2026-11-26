package com.intellihire.service;

import com.intellihire.model.JobRequiredSkill;
import com.intellihire.model.MatchResult;
import com.intellihire.model.StudentSkill;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class JobMatchingServiceTest {
    private JobMatchingService matchingService;

    @BeforeEach
    public void setup() {
        matchingService = new JobMatchingService();
    }

    @Test
    @DisplayName("Should return 100% when all required skills match")
    public void testFullMatch() {
        List<StudentSkill> studentSkills = List.of(
            createStudentSkill("Java", "java"),
            createStudentSkill("SQL", "sql"),
            createStudentSkill("Git", "git")
        );

        List<JobRequiredSkill> requiredSkills = List.of(
            createRequiredSkill("Java", "java", 1.0),
            createRequiredSkill("SQL", "sql", 1.0)
        );

        MatchResult result = matchingService.calculateMatch(studentSkills, requiredSkills);

        assertEquals(100.0, result.getBasicMatchScore(), 0.01);
        assertEquals(2, result.getTotalMatchedSkills());
        assertTrue(result.getMissingSkills().isEmpty());
        assertEquals(1, result.getAdditionalCandidateSkills().size());
        assertTrue(result.getAdditionalCandidateSkills().contains("Git"));
    }

    @Test
    @DisplayName("Should correctly calculate partial match score and missing skills")
    public void testPartialMatch() {
        // Job requires: Java, SQL, DSA, Git
        List<JobRequiredSkill> required = List.of(
            createRequiredSkill("Java", "java", 1.0),
            createRequiredSkill("SQL", "sql", 1.0),
            createRequiredSkill("DSA", "dsa", 1.0),
            createRequiredSkill("Git", "git", 1.0)
        );

        // Candidate has: Java, SQL, Python, Git
        List<StudentSkill> candidate = List.of(
            createStudentSkill("Java", "java"),
            createStudentSkill("SQL", "sql"),
            createStudentSkill("Python", "python"),
            createStudentSkill("Git", "git")
        );

        MatchResult result = matchingService.calculateMatch(candidate, required);

        // 3 out of 4 matched = 75%
        assertEquals(75.0, result.getBasicMatchScore(), 0.01);
        assertEquals(3, result.getTotalMatchedSkills());
        assertEquals(1, result.getMissingSkills().size());
        assertTrue(result.getMissingSkills().contains("DSA"));
        assertTrue(result.getAdditionalCandidateSkills().contains("Python"));
    }

    @Test
    @DisplayName("Should return 0% when no required skills match")
    public void testZeroMatch() {
        List<StudentSkill> candidate = List.of(
            createStudentSkill("HTML", "html"),
            createStudentSkill("CSS", "css")
        );

        List<JobRequiredSkill> required = List.of(
            createRequiredSkill("Java", "java", 1.5),
            createRequiredSkill("SQL", "sql", 1.0)
        );

        MatchResult result = matchingService.calculateMatch(candidate, required);

        assertEquals(0.0, result.getBasicMatchScore(), 0.01);
        assertEquals(2, result.getMissingSkills().size());
        assertFalse(result.getLearningRecommendations().isEmpty());
    }

    @Test
    @DisplayName("Should correctly compute weighted match score")
    public void testWeightedMatch() {
        // Required: Java (Weight 2.0), SQL (Weight 1.0). Total weight = 3.0
        List<JobRequiredSkill> required = List.of(
            createRequiredSkill("Java", "java", 2.0),
            createRequiredSkill("SQL", "sql", 1.0)
        );

        // Candidate only has Java
        List<StudentSkill> candidate = List.of(
            createStudentSkill("Java", "java")
        );

        MatchResult result = matchingService.calculateMatch(candidate, required);

        // Basic match = 1 / 2 = 50%
        assertEquals(50.0, result.getBasicMatchScore(), 0.01);
        // Weighted match = 2.0 / 3.0 = 66.7%
        assertEquals(66.7, result.getWeightedMatchScore(), 0.1);
    }

    @Test
    @DisplayName("Should handle empty required skills without division by zero")
    public void testEmptyRequiredSkills() {
        List<StudentSkill> candidate = List.of(createStudentSkill("Java", "java"));
        MatchResult result = matchingService.calculateMatch(candidate, new ArrayList<>());

        assertEquals(100.0, result.getBasicMatchScore(), 0.01);
        assertEquals(0, result.getTotalRequiredSkills());
    }

    private StudentSkill createStudentSkill(String name, String norm) {
        StudentSkill s = new StudentSkill();
        s.setSkillName(name);
        s.setNormalizedSkillName(norm);
        s.setConfidence(1.0);
        return s;
    }

    private JobRequiredSkill createRequiredSkill(String name, String norm, double weight) {
        JobRequiredSkill j = new JobRequiredSkill();
        j.setSkillName(name);
        j.setNormalizedSkillName(norm);
        j.setImportanceWeight(weight);
        j.setMandatory(true);
        return j;
    }
}
