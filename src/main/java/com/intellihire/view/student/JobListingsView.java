package com.intellihire.view.student;

import com.intellihire.dao.SkillDAO;
import com.intellihire.model.Job;
import com.intellihire.model.MatchResult;
import com.intellihire.model.StudentProfile;
import com.intellihire.model.StudentSkill;
import com.intellihire.service.ApplicationService;
import com.intellihire.service.JobMatchingService;
import com.intellihire.service.JobService;
import com.intellihire.util.DateUtil;
import com.intellihire.view.common.UITheme;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Modern JavaFX Browse Jobs View.
 * Provides search filtering, dynamic match ranking against student's extracted skills,
 * gap analysis dialog inspection, and one-click job application submission.
 */
public class JobListingsView extends BorderPane {

    private final StudentProfile studentProfile;
    private final JobService jobService = new JobService();
    private final SkillDAO skillDAO = new SkillDAO();
    private final JobMatchingService matchingService = new JobMatchingService();
    private final ApplicationService applicationService = new ApplicationService();

    private TextField txtSearch;
    private TextField txtLocation;
    private ComboBox<String> cmbType;
    private ComboBox<String> cmbLevel;

    private TableView<Job> jobsTable;
    private final ObservableList<Job> jobsData = FXCollections.observableArrayList();
    private final Map<Integer, MatchResult> matchMap = new HashMap<>();

    public JobListingsView(StudentProfile studentProfile) {
        this.studentProfile = studentProfile;

        setPadding(new Insets(24));
        getStyleClass().add("root");
        initUI();
        searchJobs();
    }

    private void initUI() {
        // Top Container: Title + Filters
        VBox topContainer = new VBox(12);
        topContainer.setPadding(new Insets(0, 0, 14, 0));

        VBox titleBox = new VBox(4);
        Label titleLbl = new Label("Explore Job Opportunities");
        titleLbl.getStyleClass().add("title-large");

        Label subLbl = new Label("Discover active engineering, developer, and intern openings matching your skillset.");
        subLbl.getStyleClass().add("subtitle");

        titleBox.getChildren().addAll(titleLbl, subLbl);
        topContainer.getChildren().add(titleBox);

        // Filter Bar Card
        VBox filterCard = UITheme.createCard(10);
        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(8);

        txtSearch = new TextField();
        txtSearch.setPromptText("Job title, keyword, tech...");
        txtSearch.setOnAction(e -> searchJobs());

        txtLocation = new TextField();
        txtLocation.setPromptText("City or Remote...");
        txtLocation.setOnAction(e -> searchJobs());

        cmbType = new ComboBox<>(FXCollections.observableArrayList("ALL", "FULL_TIME", "PART_TIME", "INTERNSHIP", "CONTRACT"));
        cmbType.getSelectionModel().select(0);
        cmbType.setOnAction(e -> searchJobs());

        cmbLevel = new ComboBox<>(FXCollections.observableArrayList("ALL", "ENTRY", "MID", "SENIOR"));
        cmbLevel.getSelectionModel().select(0);
        cmbLevel.setOnAction(e -> searchJobs());

        grid.add(createFieldBox("Job Title / Keyword:", txtSearch), 0, 0);
        grid.add(createFieldBox("Location:", txtLocation), 1, 0);
        grid.add(createFieldBox("Employment Type:", cmbType), 2, 0);
        grid.add(createFieldBox("Experience Level:", cmbLevel), 3, 0);

        HBox btnRow = new HBox(10);
        btnRow.setAlignment(Pos.CENTER_RIGHT);

        Button btnReset = UITheme.createSecondaryButton("Reset Filters");
        btnReset.setOnAction(e -> {
            txtSearch.clear();
            txtLocation.clear();
            cmbType.getSelectionModel().select(0);
            cmbLevel.getSelectionModel().select(0);
            searchJobs();
        });

        Button btnSearch = UITheme.createPrimaryButton("Search Jobs");
        btnSearch.setOnAction(e -> searchJobs());

        btnRow.getChildren().addAll(btnReset, btnSearch);
        filterCard.getChildren().addAll(grid, btnRow);
        topContainer.getChildren().add(filterCard);

        setTop(topContainer);

        // Center Table Card
        VBox tableCard = UITheme.createCard(10);
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        jobsTable = new TableView<>(jobsData);
        jobsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Job, String> colTitle = new TableColumn<>("Job Title");
        colTitle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));

        TableColumn<Job, String> colCompany = new TableColumn<>("Company");
        colCompany.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCompanyName()));

        TableColumn<Job, String> colLocation = new TableColumn<>("Location");
        colLocation.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getLocation()));

        TableColumn<Job, String> colType = new TableColumn<>("Type");
        colType.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmploymentType()));

        TableColumn<Job, String> colLevel = new TableColumn<>("Level");
        colLevel.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getExperienceLevel()));

        TableColumn<Job, String> colOpenings = new TableColumn<>("Openings");
        colOpenings.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getOpenings())));

        TableColumn<Job, String> colDeadline = new TableColumn<>("Deadline");
        colDeadline.setCellValueFactory(c -> new SimpleStringProperty(DateUtil.formatDate(c.getValue().getDeadline())));

        TableColumn<Job, String> colMatch = new TableColumn<>("Skill Match %");
        colMatch.setCellValueFactory(c -> {
            MatchResult mr = matchMap.get(c.getValue().getJobId());
            return new SimpleStringProperty(mr != null ? mr.getFormattedScore() : "0.0%");
        });

        jobsTable.getColumns().addAll(colTitle, colCompany, colLocation, colType, colLevel, colOpenings, colDeadline, colMatch);
        VBox.setVgrow(jobsTable, Priority.ALWAYS);

        // Bottom Actions
        HBox bottomActions = new HBox(12);
        bottomActions.setAlignment(Pos.CENTER_RIGHT);
        bottomActions.setPadding(new Insets(10, 0, 0, 0));

        Button btnViewGap = UITheme.createSecondaryButton("🔍 View Skill Gap Analysis");
        btnViewGap.setOnAction(e -> openGapAnalysis());

        Button btnApply = UITheme.createPrimaryButton("✓ Submit Application");
        btnApply.setOnAction(e -> applySelectedJob());

        bottomActions.getChildren().addAll(btnViewGap, btnApply);
        tableCard.getChildren().addAll(jobsTable, bottomActions);

        setCenter(tableCard);
    }

    private VBox createFieldBox(String label, javafx.scene.Node node) {
        VBox box = new VBox(4);
        Label l = new Label(label);
        l.getStyleClass().add("field-label");
        box.getChildren().addAll(l, node);
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    public void refreshJobs() {
        searchJobs();
    }

    public void searchJobs() {
        String keyword = txtSearch != null ? txtSearch.getText().trim() : "";
        String loc = txtLocation != null ? txtLocation.getText().trim() : "";
        String type = cmbType != null ? cmbType.getValue() : "ALL";
        String level = cmbLevel != null ? cmbLevel.getValue() : "ALL";

        List<Job> jobs = jobService.searchActiveJobs(keyword, loc, type, level);
        StudentProfile sp = com.intellihire.service.AuthService.getCurrentStudentProfile() != null ?
                com.intellihire.service.AuthService.getCurrentStudentProfile() : studentProfile;
        List<StudentSkill> studentSkills = sp != null ?
                skillDAO.getStudentSkills(sp.getStudentId()) : new ArrayList<>();

        matchMap.clear();
        for (Job j : jobs) {
            MatchResult mr = matchingService.calculateMatch(studentSkills, j.getRequiredSkills());
            matchMap.put(j.getJobId(), mr);
        }

        // Sort by match score descending
        jobs.sort((j1, j2) -> {
            MatchResult m1 = matchMap.get(j1.getJobId());
            MatchResult m2 = matchMap.get(j2.getJobId());
            double s1 = m1 != null ? m1.getBasicMatchScore() : 0;
            double s2 = m2 != null ? m2.getBasicMatchScore() : 0;
            return Double.compare(s2, s1);
        });

        jobsData.setAll(jobs);
    }

    private void openGapAnalysis() {
        Job selected = jobsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UITheme.showInfoAlert(getScene().getWindow(), "Notice", "Please select a job from the table to analyze skill gaps.");
            return;
        }

        StudentProfile sp = com.intellihire.service.AuthService.getCurrentStudentProfile() != null ?
                com.intellihire.service.AuthService.getCurrentStudentProfile() : studentProfile;
        List<StudentSkill> skills = sp != null ?
                skillDAO.getStudentSkills(sp.getStudentId()) : new ArrayList<>();
        MatchResult mr = matchingService.calculateMatch(skills, selected.getRequiredSkills());
        matchMap.put(selected.getJobId(), mr);

        SkillGapDialog dlg = new SkillGapDialog(getScene().getWindow(), selected, mr);
        dlg.showAndWait();
    }

    private void applySelectedJob() {
        StudentProfile sp = com.intellihire.service.AuthService.getCurrentStudentProfile() != null ?
                com.intellihire.service.AuthService.getCurrentStudentProfile() : studentProfile;
        if (sp == null) {
            UITheme.showErrorAlert(getScene().getWindow(), "Profile Incomplete", "Please complete your student profile before applying.");
            return;
        }

        Job selected = jobsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UITheme.showInfoAlert(getScene().getWindow(), "Notice", "Please select a job from the table to submit an application.");
            return;
        }

        List<StudentSkill> skills = skillDAO.getStudentSkills(sp.getStudentId());
        MatchResult mr = matchingService.calculateMatch(skills, selected.getRequiredSkills());
        double score = mr != null ? mr.getBasicMatchScore() : 0.0;

        boolean confirm = UITheme.showConfirmDialog(
            getScene().getWindow(),
            "Confirm Application Submission",
            "Submit job application for '" + selected.getTitle() + "' at " + selected.getCompanyName() + "?\n" +
            "Your calculated match score: " + String.format("%.1f%%", score)
        );

        if (confirm) {
            try {
                applicationService.applyForJob(sp.getStudentId(), selected.getJobId(), sp.getUserId());
                UITheme.showInfoAlert(
                    getScene().getWindow(),
                    "Application Submitted",
                    "Your application has been successfully submitted! You can track its status in 'My Applications'."
                );
            } catch (Exception ex) {
                UITheme.showErrorAlert(getScene().getWindow(), "Application Error", ex.getMessage());
            }
        }
    }
}
