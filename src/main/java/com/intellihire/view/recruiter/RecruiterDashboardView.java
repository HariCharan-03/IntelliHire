package com.intellihire.view.recruiter;

import com.intellihire.model.Application;
import com.intellihire.model.ApplicationStatus;
import com.intellihire.model.Job;
import com.intellihire.model.RecruiterProfile;
import com.intellihire.service.ApplicationService;
import com.intellihire.service.JobService;
import com.intellihire.util.DateUtil;
import com.intellihire.view.common.StatCard;
import com.intellihire.view.common.UITheme;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Modern JavaFX Recruiter Overview Dashboard.
 * Displays recruitment metric cards, native JavaFX candidate pipeline distribution PieChart,
 * and quick-access applicant evaluation table.
 */
public class RecruiterDashboardView extends BorderPane {

    private final RecruiterProfile recruiterProfile;
    private final int userId;
    private final Consumer<String> navigationHandler;

    private final JobService jobService = new JobService();
    private final ApplicationService applicationService = new ApplicationService();

    private StatCard cardActiveJobs;
    private StatCard cardTotalApplicants;
    private StatCard cardShortlisted;
    private StatCard cardSelected;

    private PieChart pieChart;
    private TableView<Application> applicantsTable;
    private final ObservableList<Application> applicantsData = FXCollections.observableArrayList();

    public RecruiterDashboardView(RecruiterProfile recruiterProfile, int userId, Consumer<String> navigationHandler) {
        this.recruiterProfile = recruiterProfile;
        this.userId = userId;
        this.navigationHandler = navigationHandler;

        setPadding(new Insets(24));
        getStyleClass().add("root");
        initUI();
        refreshData();
    }

    private void initUI() {
        // Top Header
        BorderPane topBar = new BorderPane();
        topBar.setPadding(new Insets(0, 0, 18, 0));

        VBox greeting = new VBox(4);
        Label titleLbl = new Label(recruiterProfile != null ? recruiterProfile.getCompanyName() + " Recruitment Portal" : "Recruiter Dashboard");
        titleLbl.getStyleClass().add("title-large");

        Label subLbl = new Label("Talent Acquisition Partner: " + (recruiterProfile != null ? recruiterProfile.getFullName() : "Recruiter"));
        subLbl.getStyleClass().add("subtitle");

        greeting.getChildren().addAll(titleLbl, subLbl);
        topBar.setLeft(greeting);

        HBox quickActions = new HBox(10);
        quickActions.setAlignment(Pos.CENTER_RIGHT);

        Button btnPostJob = UITheme.createPrimaryButton("+ Post New Job Opening");
        btnPostJob.setOnAction(e -> {
            CreateEditJobDialog dlg = new CreateEditJobDialog(getScene().getWindow(), recruiterProfile, userId, null, this::refreshData);
            dlg.showAndWait();
        });

        Button btnManageJobs = UITheme.createSecondaryButton("Manage Job Postings");
        btnManageJobs.setOnAction(e -> navigationHandler.accept("RECRUITER_JOBS"));

        quickActions.getChildren().addAll(btnPostJob, btnManageJobs);
        topBar.setRight(quickActions);

        setTop(topBar);

        // Center Content
        VBox centerBox = new VBox(20);

        // 1. Metric Cards Row
        HBox statsRow = new HBox(16);
        statsRow.setAlignment(Pos.CENTER);

        cardActiveJobs = new StatCard("Active Openings", "0", "Open job listings", UITheme.PRIMARY_BLUE);
        cardTotalApplicants = new StatCard("Total Applicants", "0", "Candidates applied", UITheme.WARNING_AMBER);
        cardShortlisted = new StatCard("Shortlisted", "0", "Passed initial screening", UITheme.ACCENT_TEAL);
        cardSelected = new StatCard("Hired / Selected", "0", "Final offers extended", UITheme.SUCCESS_GREEN);

        HBox.setHgrow(cardActiveJobs, Priority.ALWAYS);
        HBox.setHgrow(cardTotalApplicants, Priority.ALWAYS);
        HBox.setHgrow(cardShortlisted, Priority.ALWAYS);
        HBox.setHgrow(cardSelected, Priority.ALWAYS);

        statsRow.getChildren().addAll(cardActiveJobs, cardTotalApplicants, cardShortlisted, cardSelected);
        centerBox.getChildren().add(statsRow);

        // 2. Middle Row: Chart Card & Recent Applicants Card
        HBox midRow = new HBox(16);
        midRow.setAlignment(Pos.CENTER);
        VBox.setVgrow(midRow, Priority.ALWAYS);

        // Chart Card
        VBox chartCard = UITheme.createCard(10);
        chartCard.setPrefWidth(420);
        chartCard.setMinWidth(360);

        Label chartTitle = new Label("Applicant Pipeline Distribution");
        chartTitle.getStyleClass().add("title-medium");

        pieChart = new PieChart();
        pieChart.setLegendVisible(true);
        VBox.setVgrow(pieChart, Priority.ALWAYS);

        chartCard.getChildren().addAll(chartTitle, pieChart);

        // Recent Applicants Card
        VBox appsCard = UITheme.createCard(10);
        HBox.setHgrow(appsCard, Priority.ALWAYS);

        BorderPane appsHeader = new BorderPane();
        Label appsTitle = new Label("Recent Candidate Applications");
        appsTitle.getStyleClass().add("title-medium");
        appsHeader.setLeft(appsTitle);

        Button btnViewAll = UITheme.createSecondaryButton("View Full Pipeline");
        btnViewAll.setOnAction(e -> navigationHandler.accept("RECRUITER_APPLICANTS"));
        appsHeader.setRight(btnViewAll);

        applicantsTable = new TableView<>(applicantsData);
        applicantsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Application, String> colName = new TableColumn<>("Candidate");
        colName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStudentName()));

        TableColumn<Application, String> colJob = new TableColumn<>("Job Opening");
        colJob.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getJobTitle()));

        TableColumn<Application, String> colMatch = new TableColumn<>("Match %");
        colMatch.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.1f%%", c.getValue().getMatchScore())));

        TableColumn<Application, String> colStatus = new TableColumn<>("Stage");
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getApplicationStatus().name()));
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    setGraphic(UITheme.createStatusBadge(status));
                    setText(null);
                }
            }
        });

        applicantsTable.getColumns().addAll(colName, colJob, colMatch, colStatus);
        VBox.setVgrow(applicantsTable, Priority.ALWAYS);

        // Evaluate Button
        HBox evaluateRow = new HBox(10);
        evaluateRow.setAlignment(Pos.CENTER_RIGHT);
        Button btnEval = UITheme.createPrimaryButton("Evaluate Selected Candidate");
        btnEval.setOnAction(e -> {
            Application sel = applicantsTable.getSelectionModel().getSelectedItem();
            if (sel == null) {
                UITheme.showInfoAlert(getScene().getWindow(), "Notice", "Please select a candidate to evaluate.");
                return;
            }
            CandidateReviewDialog dlg = new CandidateReviewDialog(
                getScene().getWindow(), sel, recruiterProfile.getRecruiterId(), userId, this::refreshData
            );
            dlg.showAndWait();
        });
        evaluateRow.getChildren().add(btnEval);

        appsCard.getChildren().addAll(appsHeader, applicantsTable, evaluateRow);

        midRow.getChildren().addAll(chartCard, appsCard);
        centerBox.getChildren().add(midRow);

        setCenter(centerBox);
    }

    public void refreshData() {
        if (recruiterProfile == null) return;

        List<Job> jobs = jobService.getRecruiterJobs(recruiterProfile.getRecruiterId());
        long activeCount = jobs.stream().filter(Job::isActive).count();
        cardActiveJobs.setValue((int) activeCount);

        List<Application> apps = applicationService.getRecruiterApplications(recruiterProfile.getRecruiterId());
        cardTotalApplicants.setValue(apps.size());

        int shortlisted = 0;
        int selected = 0;
        Map<ApplicationStatus, Integer> counts = new HashMap<>();

        for (Application a : apps) {
            ApplicationStatus st = a.getApplicationStatus();
            counts.put(st, counts.getOrDefault(st, 0) + 1);
            if (st == ApplicationStatus.SHORTLISTED || st == ApplicationStatus.INTERVIEW) {
                shortlisted++;
            } else if (st == ApplicationStatus.SELECTED) {
                selected++;
            }
        }

        cardShortlisted.setValue(shortlisted);
        cardSelected.setValue(selected);

        // Update PieChart
        ObservableList<PieChart.Data> chartData = FXCollections.observableArrayList();
        if (apps.isEmpty()) {
            chartData.add(new PieChart.Data("No Applications Yet", 1));
        } else {
            for (Map.Entry<ApplicationStatus, Integer> entry : counts.entrySet()) {
                chartData.add(new PieChart.Data(entry.getKey().getDisplayName() + " (" + entry.getValue() + ")", entry.getValue()));
            }
        }
        pieChart.setData(chartData);

        // Update recent applicants table (up to 8)
        List<Application> recent = apps.size() > 8 ? apps.subList(0, 8) : apps;
        applicantsData.setAll(recent);
    }
}
