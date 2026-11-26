package com.intellihire.view.admin;

import com.intellihire.dao.AuditLogDAO;
import com.intellihire.model.AuditLog;
import com.intellihire.model.Job;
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
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;

/**
 * Modern JavaFX Job Administration View for System Administrators.
 * Inspect all recruiter job listings, moderate content, archive non-compliant postings,
 * and export job data to CSV.
 */
public class JobAdministrationView extends BorderPane {

    private final int adminUserId;
    private final JobService jobService = new JobService();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();
    private final ReportService reportService = new ReportService();

    private TableView<Job> jobsTable;
    private final ObservableList<Job> jobsData = FXCollections.observableArrayList();

    public JobAdministrationView(int adminUserId) {
        this.adminUserId = adminUserId;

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
        Label titleLbl = new Label("Platform Job Listing Moderation");
        titleLbl.getStyleClass().add("title-large");

        Label subLbl = new Label("Audit all recruiter postings, verify standards compliance, and archive or close inactive listings.");
        subLbl.getStyleClass().add("subtitle");

        titleBox.getChildren().addAll(titleLbl, subLbl);
        topBar.setLeft(titleBox);

        HBox topActions = new HBox(10);
        topActions.setAlignment(Pos.CENTER_RIGHT);

        Button btnExport = UITheme.createSecondaryButton("📥 Export All Jobs (CSV)");
        btnExport.setOnAction(e -> exportToCsv());

        Button btnRefresh = UITheme.createSecondaryButton("Refresh");
        btnRefresh.setOnAction(e -> loadJobs());

        topActions.getChildren().addAll(btnExport, btnRefresh);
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

        TableColumn<Job, String> colDate = new TableColumn<>("Created At");
        colDate.setCellValueFactory(c -> new SimpleStringProperty(DateUtil.formatTimestamp(c.getValue().getCreatedAt())));

        jobsTable.getColumns().addAll(colId, colTitle, colCompany, colLocation, colType, colLevel, colOpenings, colStatus, colDate);
        VBox.setVgrow(jobsTable, Priority.ALWAYS);

        // Bottom Actions
        HBox bottomBar = new HBox(12);
        bottomBar.setAlignment(Pos.CENTER_RIGHT);
        bottomBar.setPadding(new Insets(10, 0, 0, 0));

        Button btnClose = UITheme.createDangerButton("Close / Archive Inappropriate Listing");
        btnClose.setOnAction(e -> closeJobListing());

        bottomBar.getChildren().add(btnClose);
        card.getChildren().addAll(jobsTable, bottomBar);

        setCenter(card);
    }

    public void loadJobs() {
        List<Job> list = jobService.getAllJobsForAdmin();
        jobsData.setAll(list);
    }

    private void closeJobListing() {
        Job selected = jobsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UITheme.showInfoAlert(getScene().getWindow(), "Notice", "Please select a job listing from the table.");
            return;
        }

        if (!selected.isActive()) {
            UITheme.showInfoAlert(getScene().getWindow(), "Notice", "This job opening is already CLOSED.");
            return;
        }

        boolean confirm = UITheme.showConfirmDialog(
            getScene().getWindow(),
            "Confirm Job Moderation",
            "Archive and close job listing #" + selected.getJobId() + " (" + selected.getTitle() + " at " + selected.getCompanyName() + ")?"
        );

        if (confirm) {
            try {
                jobService.setJobStatus(selected.getJobId(), "CLOSED", 0, adminUserId, true);
                auditLogDAO.logAction(new AuditLog(
                    adminUserId,
                    "ADMIN_CLOSE_JOB",
                    "JOB",
                    selected.getJobId(),
                    "Admin closed job listing: " + selected.getTitle()
                ));
                loadJobs();
                UITheme.showInfoAlert(getScene().getWindow(), "Success", "Job listing has been closed and archived.");
            } catch (Exception ex) {
                UITheme.showErrorAlert(getScene().getWindow(), "Error", ex.getMessage());
            }
        }
    }

    private void exportToCsv() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Jobs to CSV");
        chooser.setInitialFileName("platform_jobs.csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files (*.csv)", "*.csv"));

        File target = chooser.showSaveDialog(getScene().getWindow());
        if (target != null) {
            try {
                reportService.exportAllJobs(target);
                UITheme.showInfoAlert(getScene().getWindow(), "Export Success", "Jobs data exported to:\n" + target.getAbsolutePath());
            } catch (Exception ex) {
                UITheme.showErrorAlert(getScene().getWindow(), "Export Error", ex.getMessage());
            }
        }
    }
}
