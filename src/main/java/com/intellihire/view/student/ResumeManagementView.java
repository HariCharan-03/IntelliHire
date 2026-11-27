package com.intellihire.view.student;

import com.intellihire.dao.SkillDAO;
import com.intellihire.model.Resume;
import com.intellihire.model.Skill;
import com.intellihire.model.StudentProfile;
import com.intellihire.model.StudentSkill;
import com.intellihire.service.AIService;
import com.intellihire.service.ResumeService;
import com.intellihire.view.common.UITheme;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;
import java.util.Optional;

/**
 * Modern JavaFX Resume Management & Automated Skill Extraction View.
 * Enables PDF selection, multithreaded PDFBox parsing via JavaFX Task,
 * skill inspection in TableView, and AI career guidance.
 */
public class ResumeManagementView extends BorderPane {

    private final StudentProfile studentProfile;
    private final Runnable onSkillsUpdated;
    private final ResumeService resumeService = new ResumeService();
    private final SkillDAO skillDAO = new SkillDAO();
    private final AIService aiService = new AIService();

    private Label lblResumeInfo;
    private TextArea txtExtractedText;
    private TableView<StudentSkill> skillsTable;
    private final ObservableList<StudentSkill> skillsData = FXCollections.observableArrayList();
    private ProgressBar progressBar;
    private Button btnUpload;
    private Button btnAiReview;

    public ResumeManagementView(StudentProfile studentProfile, Runnable onSkillsUpdated) {
        this.studentProfile = studentProfile;
        this.onSkillsUpdated = onSkillsUpdated;

        setPadding(new Insets(24));
        getStyleClass().add("root");
        initUI();
        loadExistingData();
    }

    public ResumeManagementView(StudentProfile studentProfile) {
        this(studentProfile, null);
    }

    private void initUI() {
        // Top Header
        BorderPane topBar = new BorderPane();
        topBar.setPadding(new Insets(0, 0, 16, 0));

        VBox titleBox = new VBox(4);
        Label titleLbl = new Label("Resume Upload & Skill Discovery");
        titleLbl.getStyleClass().add("title-large");

        Label subLbl = new Label("Upload your PDF or Image resume to automatically detect technical skills and evaluate job fit.");
        subLbl.getStyleClass().add("subtitle");

        titleBox.getChildren().addAll(titleLbl, subLbl);
        topBar.setLeft(titleBox);

        // Upload Action & Loading Indicator
        HBox uploadBox = new HBox(12);
        uploadBox.setAlignment(Pos.CENTER_RIGHT);

        progressBar = new ProgressBar();
        progressBar.setPrefWidth(160);
        progressBar.setVisible(false);

        btnUpload = UITheme.createPrimaryButton("📄 Upload Resume (PDF / Image)");
        btnUpload.setOnAction(e -> chooseAndProcessResume());

        uploadBox.getChildren().addAll(progressBar, btnUpload);
        topBar.setRight(uploadBox);

        setTop(topBar);

        // Center SplitPane: Left = Extracted Text, Right = Verified Skills Table
        SplitPane splitPane = new SplitPane();
        splitPane.setStyle("-fx-box-border: transparent; -fx-background-color: transparent;");

        // Left: Extracted Text Card
        VBox leftCard = UITheme.createCard(10);
        leftCard.setPadding(new Insets(16));

        lblResumeInfo = new Label("Resume File: None uploaded yet");
        lblResumeInfo.getStyleClass().add("title-small");

        txtExtractedText = new TextArea();
        txtExtractedText.setEditable(false);
        txtExtractedText.setWrapText(true);
        txtExtractedText.setStyle("-fx-font-family: 'Consolas', 'Menlo', monospace; -fx-font-size: 12px;");
        VBox.setVgrow(txtExtractedText, Priority.ALWAYS);

        leftCard.getChildren().addAll(lblResumeInfo, txtExtractedText);

        // Right: Skills Card
        VBox rightCard = UITheme.createCard(10);
        rightCard.setPadding(new Insets(16));

        BorderPane skillsHeader = new BorderPane();
        Label skillsTitle = new Label("Detected & Verified Technical Skills");
        skillsTitle.getStyleClass().add("title-small");
        skillsHeader.setLeft(skillsTitle);

        HBox skillsActions = new HBox(8);
        Button btnAddSkill = UITheme.createSecondaryButton("+ Add Skill");
        btnAddSkill.setOnAction(e -> promptAddSkill());

        Button btnRemoveSkill = UITheme.createSecondaryButton("Remove Selected");
        btnRemoveSkill.setOnAction(e -> removeSelectedSkill());

        skillsActions.getChildren().addAll(btnAddSkill, btnRemoveSkill);
        skillsHeader.setRight(skillsActions);

        // TableView for Skills
        skillsTable = new TableView<>(skillsData);
        skillsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<StudentSkill, String> colName = new TableColumn<>("Skill Name");
        colName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSkillName()));

        TableColumn<StudentSkill, String> colCategory = new TableColumn<>("Category");
        colCategory.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategory()));

        TableColumn<StudentSkill, String> colSource = new TableColumn<>("Source");
        colSource.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSource()));

        TableColumn<StudentSkill, String> colConf = new TableColumn<>("Confidence");
        colConf.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.0f%%", c.getValue().getConfidence() * 100)));

        skillsTable.getColumns().addAll(colName, colCategory, colSource, colConf);
        VBox.setVgrow(skillsTable, Priority.ALWAYS);

        rightCard.getChildren().addAll(skillsHeader, skillsTable);

        splitPane.getItems().addAll(leftCard, rightCard);
        splitPane.setDividerPositions(0.48);
        setCenter(splitPane);

        // Bottom Bar: AI Advisor
        HBox bottomBar = new HBox(12);
        bottomBar.setAlignment(Pos.CENTER_RIGHT);
        bottomBar.setPadding(new Insets(14, 0, 0, 0));

        btnAiReview = UITheme.createTealButton("✨ Request AI Resume Review");
        btnAiReview.setOnAction(e -> requestAiResumeReview());
        bottomBar.getChildren().add(btnAiReview);

        setBottom(bottomBar);
    }

    private void chooseAndProcessResume() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select Resume File (PDF, PNG, JPG)");
        chooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("All Supported Resumes (*.pdf, *.png, *.jpg, *.jpeg)", "*.pdf", "*.png", "*.jpg", "*.jpeg"),
            new FileChooser.ExtensionFilter("PDF Documents (*.pdf)", "*.pdf"),
            new FileChooser.ExtensionFilter("Image Resumes (*.png, *.jpg, *.jpeg)", "*.png", "*.jpg", "*.jpeg")
        );

        File selectedFile = chooser.showOpenDialog(getScene().getWindow());
        if (selectedFile != null) {
            processPdfInBackground(selectedFile);
        }
    }

    /**
     * Executes PDF text extraction and skill parsing on a background JavaFX Task
     * to keep the UI completely responsive.
     */
    private void processPdfInBackground(File pdfFile) {
        btnUpload.setDisable(true);
        progressBar.setVisible(true);

        Task<List<Skill>> task = new Task<>() {
            @Override
            protected List<Skill> call() throws Exception {
                return resumeService.processResumeUpload(studentProfile.getStudentId(), pdfFile, true);
            }
        };

        task.setOnSucceeded(e -> {
            btnUpload.setDisable(false);
            progressBar.setVisible(false);
            List<Skill> detected = task.getValue();
            UITheme.showInfoAlert(
                getScene().getWindow(),
                "Upload Success",
                "Successfully extracted " + detected.size() + " technical skills from your resume!"
            );
            loadExistingData();
            if (onSkillsUpdated != null) {
                onSkillsUpdated.run();
            }
        });

        task.setOnFailed(e -> {
            btnUpload.setDisable(false);
            progressBar.setVisible(false);
            Throwable ex = task.getException();
            String msg = ex != null && ex.getMessage() != null ? ex.getMessage() : "Please upload a valid resume.";
            UITheme.showErrorAlert(
                getScene().getWindow(),
                "Invalid Resume Document",
                msg
            );
        });

        Thread th = new Thread(task, "Resume-Parser-Worker");
        th.setDaemon(true);
        th.start();
    }

    public void loadExistingData() {
        if (studentProfile == null) return;

        Resume latest = resumeService.getLatestResume(studentProfile.getStudentId());
        if (latest != null) {
            lblResumeInfo.setText("Current Resume: " + latest.getOriginalFilename() + " (" + latest.getProcessingStatus() + ")");
            txtExtractedText.setText(latest.getExtractedText() != null ? latest.getExtractedText() : "(No text extracted)");
            txtExtractedText.positionCaret(0);
        } else {
            lblResumeInfo.setText("Resume File: None uploaded yet");
            txtExtractedText.setText("Upload your PDF resume to see extracted text and detected skills.");
        }

        List<StudentSkill> skills = skillDAO.getStudentSkills(studentProfile.getStudentId());
        skillsData.setAll(skills);
    }

    private void promptAddSkill() {
        if (studentProfile == null) return;

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Add Technical Skill");
        dialog.setHeaderText("Add Skill to Candidate Profile");
        dialog.setContentText("Enter skill name (e.g. Docker, React, Java):");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(skillName -> {
            if (!skillName.trim().isEmpty()) {
                try {
                    Skill canonical = skillDAO.findOrCreateSkill(skillName.trim(), "Technical");
                    StudentSkill ss = new StudentSkill(studentProfile.getStudentId(), canonical.getSkillId(), "MANUAL", 1.0);
                    skillDAO.saveStudentSkill(ss);
                    loadExistingData();
                    if (onSkillsUpdated != null) {
                        onSkillsUpdated.run();
                    }
                } catch (Exception ex) {
                    UITheme.showErrorAlert(getScene().getWindow(), "Error", "Failed to add skill: " + ex.getMessage());
                }
            }
        });
    }

    private void removeSelectedSkill() {
        StudentSkill selected = skillsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UITheme.showInfoAlert(getScene().getWindow(), "Notice", "Please select a skill from the table to remove.");
            return;
        }

        boolean confirm = UITheme.showConfirmDialog(
            getScene().getWindow(),
            "Confirm Removal",
            "Remove '" + selected.getSkillName() + "' from your profile?"
        );

        if (confirm) {
            skillDAO.deleteStudentSkill(studentProfile.getStudentId(), selected.getSkillId());
            loadExistingData();
            if (onSkillsUpdated != null) {
                onSkillsUpdated.run();
            }
        }
    }

    private void requestAiResumeReview() {
        String text = txtExtractedText.getText();
        if (text == null || text.trim().isEmpty() || text.contains("None uploaded yet")) {
            UITheme.showInfoAlert(getScene().getWindow(), "Notice", "Please upload a resume first before requesting an AI review.");
            return;
        }

        boolean consent = UITheme.showConfirmDialog(
            getScene().getWindow(),
            "AI Review Consent",
            "Request AI review on your resume text?\nThis analyzes your skills and recommends high-impact enhancements."
        );

        if (consent) {
            btnAiReview.setDisable(true);
            btnAiReview.setText("Generating AI Insights...");

            Task<String> aiTask = new Task<>() {
                @Override
                protected String call() {
                    return aiService.getResumeSuggestions(text, "Software Engineer");
                }
            };

            aiTask.setOnSucceeded(e -> {
                btnAiReview.setDisable(false);
                btnAiReview.setText("✨ Request AI Resume Review");
                String candName = studentProfile != null ? studentProfile.getFullName() : "Candidate";
                AIResumeReviewDialog dialog = new AIResumeReviewDialog(
                    getScene().getWindow(),
                    candName,
                    aiTask.getValue(),
                    skillsData,
                    text,
                    studentProfile != null ? studentProfile.getStudentId() : 0
                );
                dialog.showAndWait();
            });

            aiTask.setOnFailed(e -> {
                btnAiReview.setDisable(false);
                btnAiReview.setText("✨ Request AI Resume Review");
                UITheme.showErrorAlert(getScene().getWindow(), "Error", "Failed to obtain AI suggestions: " + aiTask.getException().getMessage());
            });

            Thread th = new Thread(aiTask, "AI-Review-Worker");
            th.setDaemon(true);
            th.start();
        }
    }
}
