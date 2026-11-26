package com.intellihire.view.student;

import com.intellihire.dao.SkillDAO;
import com.intellihire.model.Application;
import com.intellihire.model.ApplicationStatus;
import com.intellihire.model.Job;
import com.intellihire.model.MatchResult;
import com.intellihire.model.StudentProfile;
import com.intellihire.model.StudentSkill;
import com.intellihire.service.ApplicationService;
import com.intellihire.service.JobMatchingService;
import com.intellihire.service.JobService;
import com.intellihire.util.DateUtil;
import com.intellihire.view.common.StatCard;
import com.intellihire.view.common.UITheme;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Modern JavaFX Student Overview Dashboard.
 * Displays metric StatCards, top recommended jobs ranked by skill match score,
 * and quick-action navigation handlers.
 */
public class StudentDashboardView extends BorderPane {

    private final StudentProfile studentProfile;
    private final Consumer<String> navigationHandler;

    private final ApplicationService applicationService = new ApplicationService();
    private final JobService jobService = new JobService();
    private final JobMatchingService jobMatchingService = new JobMatchingService();
    private final SkillDAO skillDAO = new SkillDAO();

    private StatCard cardTotal;
    private StatCard cardReview;
    private StatCard cardShortlist;
    private StatCard cardSelected;

    private VBox bannerInterview;
    private Label lblInterviewJob;
    private Label lblInterviewTime;

    private TableView<Job> recommendedTable;
    private final ObservableList<Job> recommendedData = FXCollections.observableArrayList();
    private final Map<Integer, MatchResult> matchMap = new HashMap<>();

    public StudentDashboardView(StudentProfile studentProfile, Consumer<String> navigationHandler) {
        this.studentProfile = studentProfile;
        this.navigationHandler = navigationHandler;

        setPadding(new Insets(24));
        getStyleClass().add("root");
        initUI();
        refreshData();
    }

    private void initUI() {
        // 1. Top Greeting Header & Quick Actions
        BorderPane topBar = new BorderPane();
        topBar.setPadding(new Insets(0, 0, 18, 0));

        VBox greeting = new VBox(4);
        Label welcomeLbl = new Label("Welcome back, " + (studentProfile != null ? studentProfile.getFullName() : "Student") + "!");
        welcomeLbl.getStyleClass().add("title-large");

        Label subLbl = new Label("Explore personalized job opportunities and track your recruitment journey.");
        subLbl.getStyleClass().add("subtitle");

        greeting.getChildren().addAll(welcomeLbl, subLbl);
        topBar.setLeft(greeting);

        HBox quickActions = new HBox(10);
        quickActions.setAlignment(Pos.CENTER_RIGHT);

        Button btnResume = UITheme.createSecondaryButton("📄 Manage Resume & Skills");
        btnResume.setOnAction(e -> navigationHandler.accept("STUDENT_RESUME"));

        Button btnBrowse = UITheme.createPrimaryButton("💼 Browse All Jobs");
        btnBrowse.setOnAction(e -> navigationHandler.accept("STUDENT_JOBS"));

        quickActions.getChildren().addAll(btnResume, btnBrowse);
        topBar.setRight(quickActions);

        setTop(topBar);

        // Center Content: Metric Cards + Recommended Jobs Table
        VBox centerBox = new VBox(16);

        // Interview Banner (Displayed if candidate has an active scheduled interview)
        bannerInterview = new VBox(6);
        bannerInterview.setPadding(new Insets(14, 18, 14, 18));
        bannerInterview.setStyle("-fx-background-color: #EFF6FF; -fx-border-color: #3B82F6; -fx-border-width: 1.5; " +
                                 "-fx-border-radius: 8; -fx-background-radius: 8;");
        bannerInterview.setVisible(false);
        bannerInterview.setManaged(false);

        BorderPane bannerTop = new BorderPane();
        Label bannerTitle = new Label("🎉 You Have an Upcoming Interview Scheduled!");
        bannerTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1E40AF;");
        bannerTop.setLeft(bannerTitle);

        Button btnGoApps = UITheme.createPrimaryButton("View Details & Link");
        btnGoApps.setStyle("-fx-font-size: 11px; -fx-padding: 4 10 4 10;");
        btnGoApps.setOnAction(e -> navigationHandler.accept("STUDENT_APPS"));
        bannerTop.setRight(btnGoApps);

        lblInterviewJob = new Label();
        lblInterviewJob.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");

        lblInterviewTime = new Label();
        lblInterviewTime.setStyle("-fx-font-size: 12px; -fx-text-fill: #2563EB; -fx-font-weight: bold;");

        bannerInterview.getChildren().addAll(bannerTop, lblInterviewJob, lblInterviewTime);
        centerBox.getChildren().add(bannerInterview);

        // 2. Metrics Row
        HBox statsRow = new HBox(16);
        statsRow.setAlignment(Pos.CENTER);

        cardTotal = new StatCard("Total Applications", "0", "Submitted by you", UITheme.PRIMARY_BLUE);
        cardReview = new StatCard("Under Review", "0", "Recruiters reviewing", UITheme.WARNING_AMBER);
        cardShortlist = new StatCard("Shortlisted", "0", "Qualified for interview", UITheme.ACCENT_TEAL);
        cardSelected = new StatCard("Selected / Offers", "0", "Final selection offers", UITheme.SUCCESS_GREEN);

        HBox.setHgrow(cardTotal, Priority.ALWAYS);
        HBox.setHgrow(cardReview, Priority.ALWAYS);
        HBox.setHgrow(cardShortlist, Priority.ALWAYS);
        HBox.setHgrow(cardSelected, Priority.ALWAYS);

        statsRow.getChildren().addAll(cardTotal, cardReview, cardShortlist, cardSelected);
        centerBox.getChildren().add(statsRow);

        // 3. Recommended Jobs Section
        VBox tableCard = UITheme.createCard(12);
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        BorderPane tableHeader = new BorderPane();
        Label tableTitle = new Label("Top Recommended Jobs (Ranked by Skill Match %)");
        tableTitle.getStyleClass().add("title-medium");
        tableHeader.setLeft(tableTitle);

        Button btnRefresh = UITheme.createSecondaryButton("Refresh");
        btnRefresh.setOnAction(e -> refreshData());
        tableHeader.setRight(btnRefresh);

        // Table
        recommendedTable = new TableView<>(recommendedData);
        recommendedTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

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

        TableColumn<Job, String> colDeadline = new TableColumn<>("Deadline");
        colDeadline.setCellValueFactory(c -> new SimpleStringProperty(DateUtil.formatDate(c.getValue().getDeadline())));

        TableColumn<Job, String> colMatch = new TableColumn<>("Match %");
        colMatch.setCellValueFactory(c -> {
            MatchResult mr = matchMap.get(c.getValue().getJobId());
            return new SimpleStringProperty(mr != null ? mr.getFormattedScore() : "0.0%");
        });

        recommendedTable.getColumns().addAll(colTitle, colCompany, colLocation, colType, colLevel, colDeadline, colMatch);
        VBox.setVgrow(recommendedTable, Priority.ALWAYS);

        // Bottom Actions
        HBox bottomActions = new HBox(12);
        bottomActions.setAlignment(Pos.CENTER_RIGHT);
        bottomActions.setPadding(new Insets(8, 0, 0, 0));

        Button btnViewGap = UITheme.createSecondaryButton("🔍 View Skill Gap Analysis");
        btnViewGap.setOnAction(e -> {
            Job selected = recommendedTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                UITheme.showInfoAlert(getScene().getWindow(), "Notice", "Please select a job from the table.");
                return;
            }
            MatchResult mr = matchMap.get(selected.getJobId());
            SkillGapDialog dlg = new SkillGapDialog(getScene().getWindow(), selected, mr);
            dlg.showAndWait();
        });

        Button btnApply = UITheme.createPrimaryButton("Apply for Selected Job");
        btnApply.setOnAction(e -> {
            Job selected = recommendedTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                UITheme.showInfoAlert(getScene().getWindow(), "Notice", "Please select a job to apply.");
                return;
            }
            if (studentProfile == null) return;
            MatchResult mr = matchMap.get(selected.getJobId());
            double score = mr != null ? mr.getBasicMatchScore() : 0.0;
            boolean ok = UITheme.showConfirmDialog(
                getScene().getWindow(),
                "Confirm Application",
                "Apply for '" + selected.getTitle() + "' at " + selected.getCompanyName() + "?\nMatch score: " + String.format("%.1f%%", score)
            );
            if (ok) {
                try {
                    applicationService.applyForJob(studentProfile.getStudentId(), selected.getJobId(), studentProfile.getUserId());
                    UITheme.showInfoAlert(getScene().getWindow(), "Success", "Application submitted successfully!");
                    refreshData();
                } catch (Exception ex) {
                    UITheme.showErrorAlert(getScene().getWindow(), "Error", ex.getMessage());
                }
            }
        });

        bottomActions.getChildren().addAll(btnViewGap, btnApply);
        tableCard.getChildren().addAll(tableHeader, recommendedTable, bottomActions);
        centerBox.getChildren().add(tableCard);

        setCenter(centerBox);
    }

    public void refreshData() {
        if (studentProfile == null) return;

        // Refresh stats
        List<Application> myApps = applicationService.getStudentApplications(studentProfile.getStudentId());
        int total = myApps.size();
        int review = 0;
        int shortlist = 0;
        int selected = 0;

        for (Application a : myApps) {
            if (a.getApplicationStatus() == ApplicationStatus.UNDER_REVIEW || a.getApplicationStatus() == ApplicationStatus.SUBMITTED) {
                review++;
            } else if (a.getApplicationStatus() == ApplicationStatus.SHORTLISTED || a.getApplicationStatus() == ApplicationStatus.INTERVIEW) {
                shortlist++;
            } else if (a.getApplicationStatus() == ApplicationStatus.SELECTED) {
                selected++;
            }
        }

        cardTotal.setValue(total);
        cardReview.setValue(review);
        cardShortlist.setValue(shortlist);
        cardSelected.setValue(selected);

        // Update Upcoming Interview Banner
        Application upcomingInterview = null;
        for (Application a : myApps) {
            if (a.getApplicationStatus() == ApplicationStatus.INTERVIEW) {
                upcomingInterview = a;
                break;
            }
        }
        if (upcomingInterview != null) {
            bannerInterview.setVisible(true);
            bannerInterview.setManaged(true);
            lblInterviewJob.setText(upcomingInterview.getJobTitle() + " at " + upcomingInterview.getCompanyName());
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("EEEE, MMMM dd, yyyy 'at' hh:mm a");
            String dt = upcomingInterview.getInterviewTime() != null ? sdf.format(upcomingInterview.getInterviewTime()) : "Time slot to be finalized";
            lblInterviewTime.setText("📅 " + dt + " | 📍 " + (upcomingInterview.getInterviewLocation() != null ? upcomingInterview.getInterviewLocation() : "Online / Link provided"));
        } else {
            bannerInterview.setVisible(false);
            bannerInterview.setManaged(false);
        }

        // Load recommended jobs ranked by match %
        List<Job> activeJobs = jobService.searchActiveJobs("", "", "ALL", "ALL");
        List<StudentSkill> skills = skillDAO.getStudentSkills(studentProfile.getStudentId());

        matchMap.clear();
        for (Job j : activeJobs) {
            MatchResult mr = jobMatchingService.calculateMatch(skills, j.getRequiredSkills());
            matchMap.put(j.getJobId(), mr);
        }

        activeJobs.sort((j1, j2) -> {
            MatchResult m1 = matchMap.get(j1.getJobId());
            MatchResult m2 = matchMap.get(j2.getJobId());
            double s1 = m1 != null ? m1.getBasicMatchScore() : 0;
            double s2 = m2 != null ? m2.getBasicMatchScore() : 0;
            return Double.compare(s2, s1);
        });

        // Top 8
        List<Job> top = activeJobs.size() > 8 ? activeJobs.subList(0, 8) : activeJobs;
        recommendedData.setAll(top);
    }
}
