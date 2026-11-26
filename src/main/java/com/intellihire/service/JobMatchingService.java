package com.intellihire.service;

import com.intellihire.model.JobRequiredSkill;
import com.intellihire.model.MatchResult;
import com.intellihire.model.StudentSkill;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Transparent, deterministic rule-based Job Matching and Skill Gap Analysis engine.
 * Computes skill overlap percentages, weighted relevance, and actionable learning roadmaps.
 */
public class JobMatchingService {

    // Curated educational suggestions for missing skills
    private static final Map<String, List<String>> LEARNING_CURRICULUM = new HashMap<>();

    static {
        LEARNING_CURRICULUM.put("sql", List.of(
            "Master SELECT, WHERE, and ORDER BY filtering clauses.",
            "Practice INNER, LEFT, and RIGHT JOIN relational operations.",
            "Understand GROUP BY, HAVING, and aggregate functions (COUNT, SUM, AVG).",
            "Learn database indexing and schema normalization (1NF to 3NF)."
        ));
        LEARNING_CURRICULUM.put("java", List.of(
            "Reinforce Object-Oriented Programming (Polymorphism, Inheritance, Encapsulation).",
            "Master the Collections Framework (List, Set, Map implementations).",
            "Study Exception Handling and Try-with-resources resource management.",
            "Explore Multithreading, ExecutorService, and modern Stream APIs."
        ));
        LEARNING_CURRICULUM.put("spring boot", List.of(
            "Understand Dependency Injection and Inversion of Control (IoC).",
            "Build RESTful APIs with @RestController, @GetMapping, and @PostMapping.",
            "Connect databases using Spring Data JPA and Hibernate ORM.",
            "Implement security with Spring Security and JWT authentication."
        ));
        LEARNING_CURRICULUM.put("docker", List.of(
            "Understand containerization vs virtualization fundamentals.",
            "Write efficient Dockerfile definitions with multi-stage builds.",
            "Manage container lifecycles using docker run, build, and stop commands.",
            "Orchestrate multi-container setups using Docker Compose."
        ));
        LEARNING_CURRICULUM.put("kubernetes", List.of(
            "Study Kubernetes core architecture: Control Plane, Nodes, and Kubelet.",
            "Deploy Pods, Deployments, and Services using YAML manifests.",
            "Configure ConfigMaps and Secrets for runtime configuration.",
            "Explore Horizontal Pod Autoscaling and Ingress Controllers."
        ));
        LEARNING_CURRICULUM.put("git", List.of(
            "Master essential branch workflows: git checkout -b, merge, and rebase.",
            "Practice resolving merge conflicts cleanly.",
            "Understand Git staging, commit history, and interactive staging.",
            "Collaborate via Pull Requests and GitHub Code Reviews."
        ));
        LEARNING_CURRICULUM.put("data structures and algorithms", List.of(
            "Practice Arrays, Linked Lists, Stacks, and Queues implementation.",
            "Study Tree traversals (BFS, DFS) and Binary Search Trees.",
            "Master sorting algorithms and Big-O Time & Space complexity analysis.",
            "Solve dynamic programming and graph problems on LeetCode/HackerRank."
        ));
        LEARNING_CURRICULUM.put("aws", List.of(
            "Learn core computing with AWS EC2 instances and IAM security policies.",
            "Configure cloud object storage using Amazon S3 buckets.",
            "Deploy managed relational databases with Amazon RDS.",
            "Explore serverless architectures using AWS Lambda and API Gateway."
        ));
        LEARNING_CURRICULUM.put("python", List.of(
            "Master Python data structures: Lists, Tuples, Dictionaries, and Sets.",
            "Write modular code with functions, decorators, and generators.",
            "Explore data manipulation using NumPy and Pandas.",
            "Build web applications using FastAPI or Flask."
        ));
        LEARNING_CURRICULUM.put("rest apis", List.of(
            "Understand HTTP methods (GET, POST, PUT, DELETE, PATCH).",
            "Study HTTP status codes (200, 201, 400, 401, 404, 500).",
            "Design clean RESTful URI endpoints and JSON payload structures.",
            "Document APIs using OpenAPI / Swagger specifications."
        ));
    }

    public static List<String> getCurriculumForSkill(String skillName) {
        if (skillName == null) return List.of();
        return LEARNING_CURRICULUM.get(skillName.trim().toLowerCase());
    }

    /**
     * Calculates transparent match metrics comparing a candidate's skills with job requirements.
     *
     * @param studentSkills List of candidate's verified skills
     * @param requiredSkills List of job's required skills with weights
     * @return MatchResult detailing scores, overlapping skills, missing skills, and suggestions
     */
    public MatchResult calculateMatch(List<StudentSkill> studentSkills, List<JobRequiredSkill> requiredSkills) {
        MatchResult result = new MatchResult();

        // 1. Build candidate skills normalized set
        Set<String> studentSkillSet = new HashSet<>();
        Map<String, String> studentSkillDisplayNames = new HashMap<>();
        if (studentSkills != null) {
            for (StudentSkill ss : studentSkills) {
                String norm = ss.getNormalizedSkillName();
                if (norm == null || norm.trim().isEmpty()) {
                    norm = ss.getSkillName();
                }
                if (norm != null && !norm.trim().isEmpty()) {
                    String key = norm.trim().toLowerCase();
                    studentSkillSet.add(key);
                    studentSkillDisplayNames.put(key, ss.getSkillName() != null ? ss.getSkillName() : key);
                }
            }
        }

        // 2. Handle zero required skills edge case
        if (requiredSkills == null || requiredSkills.isEmpty()) {
            result.setBasicMatchScore(100.0);
            result.setWeightedMatchScore(100.0);
            result.setTotalRequiredSkills(0);
            result.setTotalMatchedSkills(0);
            result.setExplanation("This job listing has no specific required skills specified. All applicants match at 100%.");
            return result;
        }

        result.setTotalRequiredSkills(requiredSkills.size());

        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        List<String> recommendations = new ArrayList<>();

        double sumTotalWeights = 0.0;
        double sumMatchedWeights = 0.0;

        Set<String> jobSkillNormSet = new HashSet<>();

        for (JobRequiredSkill req : requiredSkills) {
            String normReq = req.getNormalizedSkillName() != null ?
                             req.getNormalizedSkillName().trim().toLowerCase() :
                             (req.getSkillName() != null ? req.getSkillName().trim().toLowerCase() : "");

            jobSkillNormSet.add(normReq);
            double weight = req.getImportanceWeight() > 0 ? req.getImportanceWeight() : 1.0;
            sumTotalWeights += weight;

            if (studentSkillSet.contains(normReq)) {
                matched.add(req.getSkillName());
                sumMatchedWeights += weight;
            } else {
                missing.add(req.getSkillName());
                // Add skill gap recommendations
                List<String> steps = LEARNING_CURRICULUM.get(normReq);
                if (steps != null) {
                    recommendations.add("Recommendations for " + req.getSkillName() + ":");
                    for (String step : steps) {
                        recommendations.add("  • " + step);
                    }
                } else {
                    recommendations.add("Recommendations for " + req.getSkillName() + ":");
                    recommendations.add("  • Review official documentation and build a hands-on project utilizing " + req.getSkillName() + ".");
                }
            }
        }

        // 3. Candidate additional skills (skills candidate has that are not required)
        List<String> additional = new ArrayList<>();
        for (String studentNorm : studentSkillSet) {
            if (!jobSkillNormSet.contains(studentNorm)) {
                additional.add(studentSkillDisplayNames.getOrDefault(studentNorm, studentNorm));
            }
        }

        Collections.sort(matched);
        Collections.sort(missing);
        Collections.sort(additional);

        result.setMatchedSkills(matched);
        result.setMissingSkills(missing);
        result.setAdditionalCandidateSkills(additional);
        result.setTotalMatchedSkills(matched.size());
        result.setLearningRecommendations(recommendations);

        // 4. Calculate Scores
        double basicScore = (matched.size() / (double) requiredSkills.size()) * 100.0;
        double weightedScore = sumTotalWeights > 0 ? (sumMatchedWeights / sumTotalWeights) * 100.0 : 100.0;

        // Round to 1 decimal place
        result.setBasicMatchScore(Math.round(basicScore * 10.0) / 10.0);
        result.setWeightedMatchScore(Math.round(weightedScore * 10.0) / 10.0);

        String explanation = String.format(
            "Score: %d of %d required skills matched (%.1f%%). Weighted score: %.1f%%. " +
            "Note: This score measures required skill overlap, not candidate hiring probability.",
            matched.size(), requiredSkills.size(), result.getBasicMatchScore(), result.getWeightedMatchScore()
        );
        result.setExplanation(explanation);

        return result;
    }
}
