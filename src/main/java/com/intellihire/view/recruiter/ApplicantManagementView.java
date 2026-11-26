package com.intellihire.view.recruiter;

import com.intellihire.model.Application;
import com.intellihire.model.Job;
import com.intellihire.model.RecruiterProfile;
import com.intellihire.service.ApplicationService;
import com.intellihire.service.JobService;
import com.intellihire.service.ReportService;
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
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Modern JavaFX Candidate Pipeline Management View.
 * Filter candidates by opening, search queries, rank by match score,
 * trigger detailed review dialog, and export reports to CSV.
 */
public class ApplicantManagementView extends BorderPane {

    private final RecruiterProfile recruiterProfile;
    private final int userId;

    private final ApplicationService applicationService = new ApplicationService();
    private final JobService jobService = new JobService();
    private final ReportService reportService = new ReportService();

    private ComboBox<String> cmbJobsFilter;
    private TextField txtSearch;
    private ComboBox<String> cmbSort;
    private ComboBox<String> cmbMatchFilter;
    private ComboBox<String> cmbStageFilter;

    private TableView<Application> applicantsTable;
    private final ObservableList<Application> applicantsData = FXCollections.observableArrayList();
    private List<Application> allApplications = new ArrayList<>();
    private List<Job> recruiterJobs = new ArrayList<>();

    public ApplicantManagementView(RecruiterProfile recruiterProfile, int userId) {
        this.recruiterProfile = recruiterProfile;
        this.userId = userId;

        setPadding(new Insets(24));
        getStyleClass().add("root");
        initUI();
        loadData();
    }

    private void initUI() {
        // Top Header + Filter Bar
        VBox topContainer = new VBox(12);
        topContainer.setPadding(new Insets(0, 0, 14, 0));

        VBox titleBox = new VBox(4);
        Label titleLbl = new Label("Candidate Recruitment Pipeline");
        titleLbl.getStyleClass().add("title-large");

        Label subLbl = new Label("Evaluate candidates, review skill compatibility, schedule interviews, and export applicant reports.");
        subLbl.getStyleClass().add("subtitle");

        titleBox.getChildren().addAll(titleLbl, subLbl);
        topContainer.getChildren().add(titleBox);

        // Filter Bar Card
        VBox filterCard = UITheme.createCard(8);
        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(8);

        cmbJobsFilter = new ComboBox<>();
        cmbJobsFilter.setOnAction(e -> applyFilterAndSort());

        txtSearch = new TextField();
        txtSearch.setPromptText("Filter candidate by name or email...");
        txtSearch.textProperty().addListener((obs, oldVal, newVal) -> applyFilterAndSort());

        cmbSort = new ComboBox<>(FXCollections.observableArrayList("Match Score (Highest First)", "Applied Date (Newest First)"));
        cmbSort.getSelectionModel().select(0);
        cmbSort.setOnAction(e -> applyFilterAndSort());

        cmbMatchFilter = new ComboBox<>(FXCollections.observableArrayList(
            "All Match Scores", ">= 50% Match", ">= 70% Match", ">= 85% Match", "100% Perfect Match"
        ));
        cmbMatchFilter.getSelectionModel().select(0);
        cmbMatchFilter.setOnAction(e -> applyFilterAndSort());

        cmbStageFilter = new ComboBox<>(FXCollections.observableArrayList(
            "All Stages", "SUBMITTED", "UNDER_REVIEW", "SHORTLISTED", "INTERVIEW", "SELECTED", "REJECTED"
        ));
        cmbStageFilter.getSelectionModel().select(0);
        cmbStageFilter.setOnAction(e -> applyFilterAndSort());

        grid.add(createField("Filter by Job Opening:", cmbJobsFilter), 0, 0);
        grid.add(createField("Search Candidate:", txtSearch), 1, 0);
        grid.add(createField("Sort Order:", cmbSort), 2, 0);
        grid.add(createField("Min Match % Threshold:", cmbMatchFilter), 0, 1);
        grid.add(createField("Filter by Stage:", cmbStageFilter), 1, 1);

        filterCard.getChildren().add(grid);
        topContainer.getChildren().add(filterCard);

        setTop(topContainer);

        // Center Table Card
        VBox card = UITheme.createCard(10);
        VBox.setVgrow(card, Priority.ALWAYS);

        applicantsTable = new TableView<>(applicantsData);
        applicantsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Application, String> colName = new TableColumn<>("Candidate Name");
        colName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStudentName()));

        TableColumn<Application, String> colEmail = new TableColumn<>("Email Address");
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStudentEmail()));

        TableColumn<Application, String> colEdu = new TableColumn<>("Education");
        colEdu.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStudentEducation() != null ? c.getValue().getStudentEducation() : "N/A"));

        TableColumn<Application, String> colJob = new TableColumn<>("Job Opening");
        colJob.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getJobTitle()));

        TableColumn<Application, String> colMatch = new TableColumn<>("Match %");
        colMatch.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.1f%%", c.getValue().getMatchScore())));

        TableColumn<Application, String> colStage = new TableColumn<>("Current Stage");
        colStage.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getApplicationStatus().name()));
        colStage.setCellFactory(col -> new TableCell<>() {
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

        TableColumn<Application, String> colDate = new TableColumn<>("Applied Date");
        colDate.setCellValueFactory(c -> new SimpleStringProperty(DateUtil.formatTimestamp(c.getValue().getAppliedAt())));

        applicantsTable.getColumns().addAll(colName, colEmail, colEdu, colJob, colMatch, colStage, colDate);
        VBox.setVgrow(applicantsTable, Priority.ALWAYS);

        // Bottom Actions
        HBox bottomBar = new HBox(12);
        bottomBar.setAlignment(Pos.CENTER_RIGHT);
        bottomBar.setPadding(new Insets(10, 0, 0, 0));

        Button btnExport = UITheme.createSecondaryButton("📥 Export Applicants (CSV)");
        btnExport.setOnAction(e -> exportToCsv());

        Button btnReview = UITheme.createPrimaryButton("🔍 Evaluate & Review Candidate");
        btnReview.setOnAction(e -> openCandidateReview());

        bottomBar.getChildren().addAll(btnExport, btnReview);
        card.getChildren().addAll(applicantsTable, bottomBar);

        setCenter(card);
    }

    private VBox createField(String label, javafx.scene.Node node) {
        VBox box = new VBox(4);
        Label l = new Label(label);
        l.getStyleClass().add("field-label");
        box.getChildren().addAll(l, node);
        GridPane.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    public void loadData() {
        if (recruiterProfile == null) return;

        recruiterJobs = jobService.getRecruiterJobs(recruiterProfile.getRecruiterId());
        cmbJobsFilter.getItems().clear();
        cmbJobsFilter.getItems().add("All Job Openings");
        for (Job j : recruiterJobs) {
            cmbJobsFilter.getItems().add("#" + j.getJobId() + " — " + j.getTitle());
        }
        cmbJobsFilter.getSelectionModel().select(0);

        allApplications = applicationService.getRecruiterApplications(recruiterProfile.getRecruiterId());
        applyFilterAndSort();
    }

    private void applyFilterAndSort() {
        if (allApplications == null) return;

        int selectedIdx = cmbJobsFilter.getSelectionModel().getSelectedIndex();
        String search = txtSearch != null ? txtSearch.getText().trim().toLowerCase() : "";

        List<Application> filtered = allApplications.stream()
            .filter(a -> {
                if (selectedIdx > 0 && selectedIdx - 1 < recruiterJobs.size()) {
                    Job target = recruiterJobs.get(selectedIdx - 1);
                    if (a.getJobId() != target.getJobId()) return false;
                }
                if (!search.isEmpty()) {
                    boolean nameMatch = a.getStudentName() != null && a.getStudentName().toLowerCase().contains(search);
                    boolean emailMatch = a.getStudentEmail() != null && a.getStudentEmail().toLowerCase().contains(search);
                    if (!nameMatch && !emailMatch) return false;
                }
                // Minimum Match Score Filter
                int matchIdx = cmbMatchFilter != null ? cmbMatchFilter.getSelectionModel().getSelectedIndex() : 0;
                if (matchIdx == 1 && a.getMatchScore() < 50.0) return false;
                if (matchIdx == 2 && a.getMatchScore() < 70.0) return false;
                if (matchIdx == 3 && a.getMatchScore() < 85.0) return false;
                if (matchIdx == 4 && a.getMatchScore() < 99.9) return false;

                // Stage Filter
                int stageIdx = cmbStageFilter != null ? cmbStageFilter.getSelectionModel().getSelectedIndex() : 0;
                if (stageIdx > 0) {
                    String selectedStage = cmbStageFilter.getValue();
                    if (!a.getApplicationStatus().name().equalsIgnoreCase(selectedStage)) return false;
                }
                return true;
            })
            .collect(Collectors.toList());

        // Sort
        if (cmbSort.getSelectionModel().getSelectedIndex() == 0) {
            filtered.sort((a, b) -> Double.compare(b.getMatchScore(), a.getMatchScore()));
        } else {
            filtered.sort((a, b) -> b.getAppliedAt().compareTo(a.getAppliedAt()));
        }

        applicantsData.setAll(filtered);
    }

    private void openCandidateReview() {
        Application selected = applicantsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UITheme.showInfoAlert(getScene().getWindow(), "Notice", "Please select a candidate from the table to evaluate.");
            return;
        }

        CandidateReviewDialog dlg = new CandidateReviewDialog(
            getScene().getWindow(),
            selected,
            recruiterProfile.getRecruiterId(),
            userId,
            this::loadData
        );
        dlg.showAndWait();
    }

    private void exportToCsv() {
        if (recruiterProfile == null || applicantsData.isEmpty()) {
            UITheme.showInfoAlert(getScene().getWindow(), "Notice", "No applicant records available to export.");
            return;
        }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Applicants to CSV");
        chooser.setInitialFileName("recruiter_applicants_" + recruiterProfile.getRecruiterId() + ".csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files (*.csv)", "*.csv"));

        File target = chooser.showSaveDialog(getScene().getWindow());
        if (target != null) {
            try {
                reportService.exportRecruiterApplicants(recruiterProfile.getRecruiterId(), target);
                UITheme.showInfoAlert(
                    getScene().getWindow(),
                    "Export Success",
                    "Applicants data successfully exported to:\n" + target.getAbsolutePath()
                );
            } catch (Exception ex) {
                UITheme.showErrorAlert(getScene().getWindow(), "Export Error", ex.getMessage());
            }
        }
    }
}
