package com.intellihire.view.student;

import com.intellihire.model.Job;
import com.intellihire.model.MatchResult;
import com.intellihire.service.AIService;
import com.intellihire.view.common.UITheme;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.util.List;

/**
 * Modern JavaFX Skill-Gap Analysis Dialog.
 * Shows transparent skill match breakdown, missing requirement chips,
 * and targeted learning recommendations.
 */
public class SkillGapDialog extends Stage {

    private final Job job;
    private final MatchResult matchResult;
    private final AIService aiService = new AIService();

    public SkillGapDialog(Window owner, Job job, MatchResult matchResult) {
        this.job = job;
        this.matchResult = matchResult;

        initModality(Modality.APPLICATION_MODAL);
        initOwner(owner);
        setTitle("Skill Gap & Compatibility Analysis — " + job.getTitle());

        initUI();
    }

    private void initUI() {
        BorderPane root = new BorderPane();
        root.setPrefSize(720, 680);
        root.getStyleClass().add("root");

        // Header
        VBox header = new VBox(6);
        header.setPadding(new Insets(18, 24, 18, 24));
        header.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E2E8F0; -fx-border-width: 0 0 1 0;");

        Label titleLbl = new Label(job.getTitle() + " @ " + job.getCompanyName());
        titleLbl.getStyleClass().add("title-large");

        HBox scoreRow = new HBox(12);
        scoreRow.setAlignment(Pos.CENTER_LEFT);

        double pct = matchResult.getBasicMatchScore();
        Label scoreBadge = new Label("Overall Match: " + matchResult.getFormattedScore() + " (Weighted: " + matchResult.getFormattedWeightedScore() + ")");
        scoreBadge.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " +
                (pct >= 70 ? UITheme.SUCCESS_GREEN : (pct >= 40 ? UITheme.WARNING_AMBER : UITheme.DANGER_RED)) + ";");

        ProgressBar matchBar = new ProgressBar(pct / 100.0);
        matchBar.setPrefWidth(180);
        if (pct >= 70) {
            matchBar.setStyle("-fx-accent: #10B981;");
        } else if (pct >= 40) {
            matchBar.setStyle("-fx-accent: #F59E0B;");
        } else {
            matchBar.setStyle("-fx-accent: #EF4444;");
        }

        scoreRow.getChildren().addAll(scoreBadge, matchBar);
        header.getChildren().addAll(titleLbl, scoreRow);
        root.setTop(header);

        // Content
        VBox contentBox = new VBox(16);
        contentBox.setPadding(new Insets(20, 24, 20, 24));

        // Explanation Card
        VBox expCard = UITheme.createCard(8);
        Label expTitle = new Label("Compatibility Assessment");
        expTitle.getStyleClass().add("title-small");
        Label expText = new Label(matchResult.getExplanation());
        expText.setWrapText(true);
        expText.getStyleClass().add("subtitle");
        expCard.getChildren().addAll(expTitle, expText);
        contentBox.getChildren().add(expCard);

        // Matched Skills Chip Section
        contentBox.getChildren().add(createSkillSection(
            "Matched Required Skills (" + matchResult.getMatchedSkills().size() + ")",
            matchResult.getMatchedSkills(),
            "skill-chip-matched"
        ));

        // Missing Skills Chip Section
        contentBox.getChildren().add(createSkillSection(
            "Missing Skills Needed for this Role (" + matchResult.getMissingSkills().size() + ")",
            matchResult.getMissingSkills(),
            "skill-chip-missing"
        ));

        // Additional Candidate Skills
        if (!matchResult.getAdditionalCandidateSkills().isEmpty()) {
            contentBox.getChildren().add(createSkillSection(
                "Your Additional Skills (" + matchResult.getAdditionalCandidateSkills().size() + ")",
                matchResult.getAdditionalCandidateSkills(),
                "skill-chip"
            ));
        }

        // Targeted Learning Roadmap
        VBox roadCard = UITheme.createCard(8);
        Label roadTitle = new Label("Targeted Learning Roadmap for Skill Gaps");
        roadTitle.getStyleClass().add("title-small");

        StringBuilder recSb = new StringBuilder();
        if (matchResult.getLearningRecommendations().isEmpty()) {
            recSb.append("Congratulations! You possess all required technical skills for this position.");
        } else {
            for (String step : matchResult.getLearningRecommendations()) {
                recSb.append(step).append("\n\n");
            }
        }

        TextArea txtRoadmap = new TextArea(recSb.toString().trim());
        txtRoadmap.setEditable(false);
        txtRoadmap.setWrapText(true);
        txtRoadmap.setPrefRowCount(5);
        txtRoadmap.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 12px;");

        roadCard.getChildren().addAll(roadTitle, txtRoadmap);
        contentBox.getChildren().add(roadCard);

        ScrollPane scroll = new ScrollPane(contentBox);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        root.setCenter(scroll);

        // Footer Actions
        HBox footer = new HBox(12);
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.setPadding(new Insets(14, 24, 14, 24));
        footer.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E2E8F0; -fx-border-width: 1 0 0 0;");

        Button btnAi = UITheme.createTealButton("✨ Get AI Preparation Advice");
        btnAi.setOnAction(e -> requestAiAdvice(btnAi));

        Button btnClose = UITheme.createPrimaryButton("Close");
        btnClose.setOnAction(e -> close());

        footer.getChildren().addAll(btnAi, btnClose);
        root.setBottom(footer);

        Scene scene = new Scene(root);
        UITheme.applyTheme(scene);
        setScene(scene);
    }

    private VBox createSkillSection(String title, List<String> skills, String chipClass) {
        VBox card = UITheme.createCard(8);
        Label lbl = new Label(title);
        lbl.getStyleClass().add("title-small");

        FlowPane flow = new FlowPane(8, 8);
        if (skills.isEmpty()) {
            Label none = new Label("(None)");
            none.getStyleClass().add("text-muted");
            flow.getChildren().add(none);
        } else {
            for (String s : skills) {
                Label chip = new Label(s);
                chip.getStyleClass().addAll("skill-chip", chipClass);
                flow.getChildren().add(chip);
            }
        }

        card.getChildren().addAll(lbl, flow);
        return card;
    }

    private void requestAiAdvice(Button btnAi) {
        boolean consent = UITheme.showConfirmDialog(
            this,
            "AI Advisory Consent",
            "Request AI preparation advice for " + job.getTitle() + "?\nThis provides targeted interview tips and study recommendations."
        );

        if (consent) {
            btnAi.setDisable(true);
            btnAi.setText("Analyzing with AI...");

            Task<String> task = new Task<>() {
                @Override
                protected String call() {
                    return aiService.getResumeSuggestions(String.join(", ", matchResult.getMatchedSkills()), job.getTitle());
                }
            };

            task.setOnSucceeded(e -> {
                btnAi.setDisable(false);
                btnAi.setText("✨ Get AI Preparation Advice");
                UITheme.showInfoAlert(this, "AI Preparation Guidance", task.getValue());
            });

            task.setOnFailed(e -> {
                btnAi.setDisable(false);
                btnAi.setText("✨ Get AI Preparation Advice");
                UITheme.showErrorAlert(this, "AI Advisory", "Failed to retrieve AI advice: " + task.getException().getMessage());
            });

            Thread th = new Thread(task, "AI-Gap-Worker");
            th.setDaemon(true);
            th.start();
        }
    }
}
