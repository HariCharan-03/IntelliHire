package com.intellihire.view.recruiter;

import com.intellihire.model.Job;
import com.intellihire.model.RecruiterProfile;
import com.intellihire.service.JobService;
import com.intellihire.util.DateUtil;
import com.intellihire.view.common.UITheme;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Modern JavaFX Recruiter Job Postings Management View.
 * Displays jobs created by recruiter, provides edit dialogs, and toggles active/closed states.
 */
public class JobManagementView extends BorderPane {

    private final RecruiterProfile recruiterProfile;
    private final int userId;
    private final JobService jobService = new JobService();

    private TableView<Job> jobsTable;
    private final ObservableList<Job> jobsData = FXCollections.observableArrayList();

    public JobManagementView(RecruiterProfile recruiterProfile, int userId) {
        this.recruiterProfile = recruiterProfile;
        this.userId = userId;

        setPadding(new Insets(24));
        getStyleClass().add("root");
        initUI();
        loadJobs();
    }

    private void initUI() {
        // Top Header
        BorderPane topBar = new BorderPane();
        topBar.setPadding(new Insets(0, 0, 16, 0));

        VBox titleBox = new VBox(4);
        Label titleLbl = new Label("Manage Job Postings");
        titleLbl.getStyleClass().add("title-large");

        Label subLbl = new Label("Create, modify requirements, or close openings for " +
                (recruiterProfile != null ? recruiterProfile.getCompanyName() : "your company") + ".");
        subLbl.getStyleClass().add("subtitle");

        titleBox.getChildren().addAll(titleLbl, subLbl);
        topBar.setLeft(titleBox);

        HBox topActions = new HBox(10);
        topActions.setAlignment(Pos.CENTER_RIGHT);

        Button btnCreate = UITheme.createPrimaryButton("+ Post New Job Opening");
        btnCreate.setOnAction(e -> openCreateDialog());

        Button btnRefresh = UITheme.createSecondaryButton("Refresh");
        btnRefresh.setOnAction(e -> loadJobs());

        topActions.getChildren().addAll(btnCreate, btnRefresh);
        topBar.setRight(topActions);

        setTop(topBar);

        // Center Table Card
        VBox card = UITheme.createCard(10);
        VBox.setVgrow(card, Priority.ALWAYS);

        jobsTable = new TableView<>(jobsData);
        jobsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Job, String> colId = new TableColumn<>("Job ID");
        colId.setPrefWidth(80);
        colId.setCellValueFactory(c -> new SimpleStringProperty("#" + c.getValue().getJobId()));

        TableColumn<Job, String> colTitle = new TableColumn<>("Job Title");
        colTitle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));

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

        TableColumn<Job, String> colSkills = new TableColumn<>("Required Skills");
        colSkills.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRequiredSkills().size() + " skills"));

        TableColumn<Job, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getJobStatus()));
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

        jobsTable.getColumns().addAll(colId, colTitle, colLocation, colType, colLevel, colOpenings, colDeadline, colSkills, colStatus);
        VBox.setVgrow(jobsTable, Priority.ALWAYS);

        // Bottom Actions
        HBox bottomBar = new HBox(12);
        bottomBar.setAlignment(Pos.CENTER_RIGHT);
        bottomBar.setPadding(new Insets(10, 0, 0, 0));

        Button btnEdit = UITheme.createSecondaryButton("Edit Selected Job");
        btnEdit.setOnAction(e -> openEditDialog());

        Button btnToggle = UITheme.createSecondaryButton("Toggle Status (Active / Closed)");
        btnToggle.setOnAction(e -> toggleJobStatus());

        bottomBar.getChildren().addAll(btnEdit, btnToggle);
        card.getChildren().addAll(jobsTable, bottomBar);

        setCenter(card);
    }

    public void loadJobs() {
        if (recruiterProfile == null) return;
        List<Job> list = jobService.getRecruiterJobs(recruiterProfile.getRecruiterId());
        jobsData.setAll(list);
    }

    private void openCreateDialog() {
        CreateEditJobDialog dlg = new CreateEditJobDialog(getScene().getWindow(), recruiterProfile, userId, null, this::loadJobs);
        dlg.showAndWait();
    }

    private void openEditDialog() {
        Job selected = jobsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UITheme.showInfoAlert(getScene().getWindow(), "Notice", "Please select a job listing from the table to edit.");
            return;
        }

        CreateEditJobDialog dlg = new CreateEditJobDialog(getScene().getWindow(), recruiterProfile, userId, selected, this::loadJobs);
        dlg.showAndWait();
    }

    private void toggleJobStatus() {
        Job selected = jobsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UITheme.showInfoAlert(getScene().getWindow(), "Notice", "Please select a job listing from the table.");
            return;
        }

        String targetStatus = selected.isActive() ? "CLOSED" : "ACTIVE";
        boolean confirm = UITheme.showConfirmDialog(
            getScene().getWindow(),
            "Confirm Status Change",
            "Change status of '" + selected.getTitle() + "' to " + targetStatus + "?"
        );

        if (confirm) {
            try {
                jobService.setJobStatus(selected.getJobId(), targetStatus, recruiterProfile.getRecruiterId(), userId, false);
                loadJobs();
            } catch (Exception ex) {
                UITheme.showErrorAlert(getScene().getWindow(), "Error", ex.getMessage());
            }
        }
    }
}
