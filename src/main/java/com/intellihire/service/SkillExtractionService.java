package com.intellihire.service;

import com.intellihire.dao.SkillDAO;
import com.intellihire.model.Skill;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Intelligent rule-based skill extraction engine.
 * Uses exact word boundaries, synonym dictionary mapping, and canonical normalization
 * to eliminate false positives (e.g. prevents matching 'C' in 'CAT' or 'Java' in 'JavaScript').
 */
public class SkillExtractionService {
    private final SkillDAO skillDAO;

    // Synonym normalization map: canonical lower-case skill -> synonyms/variations
    private static final Map<String, List<String>> SYNONYMS = new HashMap<>();

    static {
        SYNONYMS.put("java", List.of("java", "core java", "j2se", "jdk"));
        SYNONYMS.put("python", List.of("python", "python3", "py"));
        SYNONYMS.put("c++", List.of("c++", "cpp"));
        SYNONYMS.put("c#", List.of("c#", "c-sharp"));
        SYNONYMS.put("sql", List.of("sql", "structured query language"));
        SYNONYMS.put("mysql", List.of("mysql"));
        SYNONYMS.put("postgresql", List.of("postgresql", "postgres", "psql"));
        SYNONYMS.put("mongodb", List.of("mongodb", "mongo"));
        SYNONYMS.put("spring boot", List.of("spring boot", "springboot"));
        SYNONYMS.put("spring", List.of("spring framework", "spring"));
        SYNONYMS.put("data structures and algorithms", List.of("data structures and algorithms", "dsa", "data structures & algorithms"));
        SYNONYMS.put("data structures", List.of("data structures"));
        SYNONYMS.put("algorithms", List.of("algorithms", "algorithmic problem solving"));
        SYNONYMS.put("git", List.of("git"));
        SYNONYMS.put("github", List.of("github"));
        SYNONYMS.put("linux", List.of("linux", "unix", "ubuntu"));
        SYNONYMS.put("docker", List.of("docker", "containerization"));
        SYNONYMS.put("kubernetes", List.of("kubernetes", "k8s"));
        SYNONYMS.put("aws", List.of("aws", "amazon web services"));
        SYNONYMS.put("rest apis", List.of("rest apis", "rest api", "restful api", "restful apis", "rest"));
        SYNONYMS.put("html", List.of("html", "html5"));
        SYNONYMS.put("css", List.of("css", "css3"));
        SYNONYMS.put("javascript", List.of("javascript", "js", "es6"));
        SYNONYMS.put("react", List.of("react", "react.js", "reactjs"));
        SYNONYMS.put("node.js", List.of("node.js", "nodejs", "node"));
        SYNONYMS.put("machine learning", List.of("machine learning", "ml"));
        SYNONYMS.put("deep learning", List.of("deep learning", "dl", "neural networks"));
    }

    public SkillExtractionService() {
        this.skillDAO = new SkillDAO();
    }

    public SkillExtractionService(SkillDAO skillDAO) {
        this.skillDAO = skillDAO;
    }

    /**
     * Extracts skills identified in text with confidence ratings.
     * Uses strict word boundary regex to prevent arbitrary substring matches.
     *
     * @param resumeText Extracted text content
     * @return Set of unique canonical Skill objects found
     */
    public Set<Skill> extractSkills(String resumeText) {
        if (resumeText == null || resumeText.trim().isEmpty()) {
            return Collections.emptySet();
        }

        String lowerText = resumeText.toLowerCase();
        Set<Skill> matchedSkills = new HashSet<>();

        // Fetch canonical skills from DB master dictionary
        List<Skill> allMasterSkills = skillDAO.findAllSkills();
        Map<String, Skill> masterMap = new HashMap<>();
        for (Skill s : allMasterSkills) {
            masterMap.put(s.getNormalizedSkillName(), s);
        }

        // Iterate through canonical synonym definitions
        for (Map.Entry<String, List<String>> entry : SYNONYMS.entrySet()) {
            String canonical = entry.getKey();
            List<String> terms = entry.getValue();

            boolean found = false;
            for (String term : terms) {
                // Word boundary check: \bterm\b with special character handling (e.g. C++, C#)
                Pattern pattern = buildPattern(term);
                Matcher matcher = pattern.matcher(lowerText);
                if (matcher.find()) {
                    found = true;
                    break;
                }
            }

            if (found) {
                Skill skill = masterMap.get(canonical);
                if (skill == null) {
                    // Title-case display name
                    String displayName = formatDisplayName(canonical);
                    skill = skillDAO.findOrCreateSkill(displayName, "Technical");
                    masterMap.put(canonical, skill);
                }
                matchedSkills.add(skill);
            }
        }

        return matchedSkills;
    }

    private Pattern buildPattern(String term) {
        // If term has special punctuation like C++, C#, node.js
        String escaped = Pattern.quote(term);
        // If starts/ends with alphanumeric, apply word boundary \b
        String prefix = Character.isLetterOrDigit(term.charAt(0)) ? "\\b" : "";
        String suffix = Character.isLetterOrDigit(term.charAt(term.length() - 1)) ? "\\b" : "";
        return Pattern.compile(prefix + escaped + suffix, Pattern.CASE_INSENSITIVE);
    }

    private String formatDisplayName(String canonical) {
        if ("aws".equalsIgnoreCase(canonical)) return "AWS";
        if ("sql".equalsIgnoreCase(canonical)) return "SQL";
        if ("html".equalsIgnoreCase(canonical)) return "HTML";
        if ("css".equalsIgnoreCase(canonical)) return "CSS";
        if ("dsa".equalsIgnoreCase(canonical)) return "Data Structures and Algorithms";

        String[] parts = canonical.split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (!p.isEmpty()) {
                sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1)).append(" ");
            }
        }
        return sb.toString().trim();
    }
}
