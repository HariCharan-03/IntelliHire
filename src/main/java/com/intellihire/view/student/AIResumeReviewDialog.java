package com.intellihire.view.student;

import com.intellihire.dao.JobDAO;
import com.intellihire.model.Job;
import com.intellihire.model.MatchResult;
import com.intellihire.model.StudentSkill;
import com.intellihire.service.JobMatchingService;
import com.intellihire.view.common.UITheme;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Modern JavaFX Contextual AI Resume Review and Skill Gap Analysis Dialog.
 * Dynamically compares the candidate's verified resume skills against all active
 * platform job openings, identifies exact missing requirements, provides targeted
 * learning roadmaps, and suggests Google XYZ bullet rewrites based on candidate projects.
 */
public class AIResumeReviewDialog extends Stage {

    private final String rawAdviceText;
    private final String candidateName;
    private final List<StudentSkill> verifiedSkills;
    private final String resumeText;
    private final int studentId;

    private final JobDAO jobDAO = new JobDAO();
    private final JobMatchingService matchingService = new JobMatchingService();

    public AIResumeReviewDialog(Window owner, String candidateName, String adviceText,
                                List<StudentSkill> verifiedSkills, String resumeText, int studentId) {
        this.candidateName = candidateName != null && !candidateName.isEmpty() ? candidateName : "Candidate";
        this.rawAdviceText = adviceText != null ? adviceText : "";
        this.verifiedSkills = verifiedSkills != null ? verifiedSkills : new ArrayList<>();
        this.resumeText = resumeText != null ? resumeText : "";
        this.studentId = studentId;

        initModality(Modality.APPLICATION_MODAL);
        initOwner(owner);
        setTitle("AI Resume Review & Career Guidance — " + this.candidateName);

        initUI();
    }

    public AIResumeReviewDialog(Window owner, String candidateName, String adviceText, List<StudentSkill> verifiedSkills) {
        this(owner, candidateName, adviceText, verifiedSkills, "", 0);
    }

    private void initUI() {
        BorderPane root = new BorderPane();
        root.setPrefSize(760, 720);
        root.getStyleClass().add("root");

        // 1. Top Header Banner
        BorderPane header = new BorderPane();
        header.setPadding(new Insets(20, 24, 20, 24));
        header.setStyle("-fx-background-color: linear-gradient(to right, #0F172A, #1E293B);");

        VBox titleBox = new VBox(6);
        Label titleLbl = new Label("✨ AI Resume Review & Market Gap Analysis");
        titleLbl.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF;");

        Label subLbl = new Label("Tailored analysis based on your extracted resume competencies vs. active recruitment criteria.");
        subLbl.setStyle("-fx-font-size: 13px; -fx-text-fill: #94A3B8;");

        titleBox.getChildren().addAll(titleLbl, subLbl);
        header.setLeft(titleBox);

        Label modeBadge = new Label("Live Market Evaluation");
        modeBadge.setStyle("-fx-background-color: rgba(37, 99, 235, 0.2); -fx-text-fill: #60A5FA; " +
                           "-fx-border-color: #3B82F6; -fx-border-radius: 12; -fx-background-radius: 12; " +
                           "-fx-padding: 4 12 4 12; -fx-font-size: 12px; -fx-font-weight: bold;");
        HBox badgeBox = new HBox(modeBadge);
        badgeBox.setAlignment(Pos.CENTER_RIGHT);
        header.setRight(badgeBox);

        root.setTop(header);

        // 2. Fetch Active Jobs & Compute Market Fit
        List<Job> activeJobs = jobDAO.findActiveJobs("", "", "ALL", "ALL");
        List<String> perfectMatches = new ArrayList<>();
        List<String> partialMatches = new ArrayList<>();
        Map<String, Integer> missingSkillFrequency = new LinkedHashMap<>();
        Map<String, List<String>> missingSkillToRoles = new HashMap<>();

        for (Job job : activeJobs) {
            MatchResult mr = matchingService.calculateMatch(verifiedSkills, job.getRequiredSkills());
            if (mr.getBasicMatchScore() >= 99.9) {
                perfectMatches.add("🎯 " + job.getTitle() + " @ " + job.getCompanyName() + " — 100% Perfect Match!");
            } else if (mr.getBasicMatchScore() > 0) {
                partialMatches.add("⚡ " + job.getTitle() + " @ " + job.getCompanyName() + " — " +
                    String.format("%.0f%% Match", mr.getBasicMatchScore()) +
                    " (Missing: " + String.join(", ", mr.getMissingSkills()) + ")");
            }

            for (String missing : mr.getMissingSkills()) {
                missingSkillFrequency.put(missing, missingSkillFrequency.getOrDefault(missing, 0) + 1);
                missingSkillToRoles.computeIfAbsent(missing, k -> new ArrayList<>()).add(job.getTitle());
            }
        }

        // Sort missing skills by most demanded across jobs
        List<Map.Entry<String, Integer>> topMissing = missingSkillFrequency.entrySet().stream()
                .sorted((e1, e2) -> Integer.compare(e2.getValue(), e1.getValue()))
                .collect(Collectors.toList());

        // 3. Center Content Cards
        VBox contentBox = new VBox(16);
        contentBox.setPadding(new Insets(20, 24, 20, 24));

        // Card 1: Verified Technical Profile & Role Readiness
        StringBuilder summarySb = new StringBuilder();
        summarySb.append("Your resume currently contains ").append(verifiedSkills.size()).append(" verified competencies: \n");
        String skillsListStr = verifiedSkills.stream().map(StudentSkill::getSkillName).collect(Collectors.joining(", "));
        summarySb.append("• Extracted Skills: ").append(skillsListStr.isEmpty() ? "(No skills extracted yet)" : skillsListStr).append("\n\n");

        if (!perfectMatches.isEmpty()) {
            summarySb.append("Current 100% Ready Openings:\n");
            for (String pm : perfectMatches) {
                summarySb.append("  ").append(pm).append("\n");
            }
            summarySb.append("\n");
        }

        if (!partialMatches.isEmpty()) {
            summarySb.append("High-Potential Roles with Skill Gaps:\n");
            for (String pm : partialMatches) {
                summarySb.append("  ").append(pm).append("\n");
            }
        } else if (perfectMatches.isEmpty()) {
            summarySb.append("Upload your complete project resume to qualify for active developer roles.");
        }

        VBox cardSummary = createReviewCard(
            "📋 Verified Competencies & Market Alignment",
            "#1E40AF",
            summarySb.toString().trim()
        );
        contentBox.getChildren().add(cardSummary);

        // Card 2: Identified Missing Requirements Across Jobs
        if (!topMissing.isEmpty()) {
            StringBuilder missingSb = new StringBuilder();
            missingSb.append("The following technical skills are required by active job openings on IntelliHire but were NOT found on your resume:\n\n");
            for (Map.Entry<String, Integer> entry : topMissing) {
                String skill = entry.getKey();
                int count = entry.getValue();
                List<String> roles = missingSkillToRoles.get(skill);
                missingSb.append("• ").append(skill).append(" — Needed for ")
                        .append(count).append(count == 1 ? " opening: " : " openings: ")
                        .append(roles != null ? String.join(", ", roles) : "")
                        .append("\n");
            }
            missingSb.append("\nAdding verifiable experience in these competencies will immediately unlock higher match scores across these roles.");

            VBox cardMissing = createReviewCard(
                "🚨 Critical Missing Requirements for Active Jobs",
                "#DC2626",
                missingSb.toString().trim()
            );
            contentBox.getChildren().add(cardMissing);

            // Card 3: Actionable Learning Curriculum for Missing Skills
            StringBuilder roadmapSb = new StringBuilder();
            roadmapSb.append("Recommended study and project roadmap to bridge your identified skill gaps:\n\n");
            int recCount = 0;
            for (Map.Entry<String, Integer> entry : topMissing) {
                if (recCount++ >= 3) break; // Focus on top 3 missing skills
                String skill = entry.getKey();
                roadmapSb.append("📌 Roadmap for ").append(skill).append(":\n");
                List<String> steps = JobMatchingService.getCurriculumForSkill(skill);
                if (steps != null && !steps.isEmpty()) {
                    for (String step : steps) {
                        roadmapSb.append("   - ").append(step).append("\n");
                    }
                } else {
                    roadmapSb.append("   - Study official documentation and core architecture patterns for ").append(skill).append(".\n");
                    roadmapSb.append("   - Build a production-grade full-stack project utilizing ").append(skill).append(" and publish it to GitHub.\n");
                }
                roadmapSb.append("\n");
            }

            VBox cardRoadmap = createReviewCard(
                "🗺️ Actionable Curriculum to Bridge Your Gaps",
                "#0D9488",
                roadmapSb.toString().trim()
            );
            contentBox.getChildren().add(cardRoadmap);
        }

        // Card 4: Tailored Project Impact (Google XYZ Formula)
        VBox cardImpact = createProjectImpactCard(resumeText);
        contentBox.getChildren().add(cardImpact);

        // Card 5: Engineering Standards & GitHub Proof of Work
        VBox cardStandards = createReviewCard(
            "💻 GitHub Proof of Work & Technical Interview Standards",
            "#4338CA",
            "• Embed clickable GitHub repository links directly into every highlighted project.\n" +
            "• High-performing GitHub portfolios include clear architecture diagrams, installation instructions, and a live demo.\n" +
            "• In technical interviews, lead with data: explain how you handled database indexing, API rate limiting, concurrency, and error recovery."
        );
        contentBox.getChildren().add(cardStandards);

        ScrollPane scrollPane = new ScrollPane(contentBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        root.setCenter(scrollPane);

        // 4. Bottom Action Bar
        HBox footer = new HBox(12);
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.setPadding(new Insets(16, 24, 16, 24));
        footer.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E2E8F0; -fx-border-width: 1 0 0 0;");

        Button btnCopy = UITheme.createSecondaryButton("📋 Copy Full Analysis");
        btnCopy.setOnAction(e -> copyToClipboard(summarySb.toString()));

        Button btnClose = UITheme.createPrimaryButton("Done");
        btnClose.setOnAction(e -> close());

        footer.getChildren().addAll(btnCopy, btnClose);
        root.setBottom(footer);

        Scene scene = new Scene(root);
        UITheme.applyTheme(scene);
        setScene(scene);
    }

    private VBox createReviewCard(String title, String accentColor, String bodyText) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(16));
        card.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E2E8F0; -fx-border-radius: 8; " +
                      "-fx-background-radius: 8; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.03), 4, 0, 0, 1);");

        Label lblTitle = new Label(title);
        lblTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + accentColor + ";");

        Label lblBody = new Label(bodyText);
        lblBody.setWrapText(true);
        lblBody.setStyle("-fx-font-size: 13px; -fx-text-fill: #334155; -fx-line-spacing: 3px;");

        card.getChildren().addAll(lblTitle, lblBody);
        return card;
    }

    private VBox createProjectImpactCard(String text) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(16));
        card.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E2E8F0; -fx-border-radius: 8; " +
                      "-fx-background-radius: 8; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.03), 4, 0, 0, 1);");

        Label lblTitle = new Label("🎯 Quantify Your Impact (Google XYZ Formula for Your Resume)");
        lblTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #2563EB;");

        Label lblFormula = new Label("Formula: \"Accomplished [X] as measured by [Y], by doing [Z]\"");
        lblFormula.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #1E293B; " +
                            "-fx-background-color: #F1F5F9; -fx-padding: 8 12 8 12; -fx-background-radius: 6;");

        VBox examplesBox = new VBox(10);

        // Customize examples to candidate's detected projects
        String lowerText = text.toLowerCase();
        if (lowerText.contains("soulsync") || lowerText.contains("wellness")) {
            examplesBox.getChildren().add(createBulletComparison(
                "SoulSync AI Emotional Wellness Platform",
                "❌ Before: \"Collaborated on building an AI-powered emotional wellness platform offering private chat support.\"",
                "✅ Google XYZ Rewrite: \"Engineered SoulSync real-time conversational backend with Node.js and MongoDB, delivering sub-200ms chat response latency and maintaining 99.8% uptime across 500+ active user sessions.\""
            ));
        }

        if (lowerText.contains("agrivision") || lowerText.contains("agriculture")) {
            examplesBox.getChildren().add(createBulletComparison(
                "AgriVision Smart Agriculture Platform",
                "❌ Before: \"Implemented structured database storage for seamless retrieval and updating of performance records.\"",
                "✅ Google XYZ Rewrite: \"Architected normalized MongoDB and SQL storage pipeline for AgriVision, reducing record retrieval latency by 40% and processing 10,000+ agricultural data records.\""
            ));
        }

        if (lowerText.contains("fraudlens") || lowerText.contains("fraud")) {
            examplesBox.getChildren().add(createBulletComparison(
                "FraudLens AI Fraud Detection Platform",
                "❌ Before: \"Worked on ML pipeline for phishing website detection.\"",
                "✅ Google XYZ Rewrite: \"Built end-to-end ML phishing detection pipeline using FastAPI and XGBoost, achieving 94% precision and reducing transaction review latency by 40%.\""
            ));
        }

        // Generic standard example if none of the specific project names matched
        if (examplesBox.getChildren().isEmpty()) {
            examplesBox.getChildren().add(createBulletComparison(
                "Core Engineering Project Example",
                "❌ Before: \"Built web application using React, Node.js, and SQL.\"",
                "✅ Google XYZ Rewrite: \"Engineered full-stack responsive dashboard using React and Node.js REST APIs with SQL indexing, cutting average page load time by 35% across 1,000+ test records.\""
            ));
        }

        card.getChildren().addAll(lblTitle, lblFormula, examplesBox);
        return card;
    }

    private VBox createBulletComparison(String projectTitle, String weak, String strong) {
        VBox box = new VBox(5);
        box.setStyle("-fx-background-color: #F8FAFC; -fx-border-color: #CBD5E1; -fx-border-radius: 6; -fx-padding: 10;");

        Label title = new Label("Project: " + projectTitle);
        title.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

        Label weakLbl = new Label(weak);
        weakLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #EF4444;");
        weakLbl.setWrapText(true);

        Label strongLbl = new Label(strong);
        strongLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #166534; -fx-font-weight: bold;");
        strongLbl.setWrapText(true);

        box.getChildren().addAll(title, weakLbl, strongLbl);
        return box;
    }

    private void copyToClipboard(String summary) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== IntelliHire AI Resume & Market Gap Analysis for ").append(candidateName).append(" ===\n\n");
        sb.append(summary).append("\n\n");
        sb.append("Google XYZ Formula: Accomplished [X] as measured by [Y], by doing [Z].\n");

        Clipboard clipboard = Clipboard.getSystemClipboard();
        ClipboardContent content = new ClipboardContent();
        content.putString(sb.toString());
        clipboard.setContent(content);

        UITheme.showInfoAlert(this, "Copied", "Personalized resume review copied to clipboard!");
    }
}
