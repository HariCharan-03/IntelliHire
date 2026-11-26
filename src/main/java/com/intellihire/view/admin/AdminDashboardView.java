package com.intellihire.view.admin;

import com.intellihire.dao.ApplicationDAO;
import com.intellihire.dao.AuditLogDAO;
import com.intellihire.dao.JobDAO;
import com.intellihire.dao.UserDAO;
import com.intellihire.model.Application;
import com.intellihire.model.ApplicationStatus;
import com.intellihire.model.AuditLog;
import com.intellihire.model.UserRole;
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
 * Modern JavaFX Administrator Overview Dashboard.
 * Displays platform-wide statistics, native JavaFX status distribution PieChart,
 * and live system audit activity.
 */
public class AdminDashboardView extends BorderPane {

    private final Consumer<String> navigationHandler;

    private final UserDAO userDAO = new UserDAO();
    private final JobDAO jobDAO = new JobDAO();
    private final ApplicationDAO applicationDAO = new ApplicationDAO();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    private StatCard cardStudents;
    private StatCard cardRecruiters;
    private StatCard cardJobs;
    private StatCard cardApps;

    private PieChart statusPieChart;
    private TableView<AuditLog> auditTable;
    private final ObservableList<AuditLog> auditData = FXCollections.observableArrayList();

    public AdminDashboardView(Consumer<String> navigationHandler) {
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

        VBox titleBox = new VBox(4);
        Label titleLbl = new Label("Platform Administration Console");
        titleLbl.getStyleClass().add("title-large");

        Label subLbl = new Label("System health, user accounts governance, compliance audit records, and platform analytics.");
        subLbl.getStyleClass().add("subtitle");

        titleBox.getChildren().addAll(titleLbl, subLbl);
        topBar.setLeft(titleBox);

        HBox topActions = new HBox(10);
        topActions.setAlignment(Pos.CENTER_RIGHT);

        Button btnManageUsers = UITheme.createSecondaryButton("Manage Users");
        btnManageUsers.setOnAction(e -> navigationHandler.accept("ADMIN_USERS"));

        Button btnManageJobs = UITheme.createSecondaryButton("Job Moderation");
        btnManageJobs.setOnAction(e -> navigationHandler.accept("ADMIN_JOBS"));

        topActions.getChildren().addAll(btnManageUsers, btnManageJobs);
        topBar.setRight(topActions);

        setTop(topBar);

        // Center Content
        VBox centerBox = new VBox(20);

        // 1. KPI Stats Row
        HBox statsRow = new HBox(16);
        statsRow.setAlignment(Pos.CENTER);

        cardStudents = new StatCard("Student Candidates", "0", "Registered candidates", UITheme.PRIMARY_BLUE);
        cardRecruiters = new StatCard("Recruiters & Companies", "0", "Corporate accounts", UITheme.ACCENT_TEAL);
        cardJobs = new StatCard("Active Job Listings", "0", "Open opportunities", UITheme.WARNING_AMBER);
        cardApps = new StatCard("Total Applications", "0", "Processed on platform", UITheme.SUCCESS_GREEN);

        HBox.setHgrow(cardStudents, Priority.ALWAYS);
        HBox.setHgrow(cardRecruiters, Priority.ALWAYS);
        HBox.setHgrow(cardJobs, Priority.ALWAYS);
        HBox.setHgrow(cardApps, Priority.ALWAYS);

        statsRow.getChildren().addAll(cardStudents, cardRecruiters, cardJobs, cardApps);
        centerBox.getChildren().add(statsRow);

        // 2. Middle Row: Chart Card & Recent Audit Logs
        HBox midRow = new HBox(16);
        midRow.setAlignment(Pos.CENTER);
        VBox.setVgrow(midRow, Priority.ALWAYS);

        // Chart Card
        VBox chartCard = UITheme.createCard(10);
        chartCard.setPrefWidth(420);
        chartCard.setMinWidth(360);

        Label chartTitle = new Label("Platform Application Status Distribution");
        chartTitle.getStyleClass().add("title-medium");

        statusPieChart = new PieChart();
        statusPieChart.setLegendVisible(true);
        VBox.setVgrow(statusPieChart, Priority.ALWAYS);

        chartCard.getChildren().addAll(chartTitle, statusPieChart);

        // Audit Card
        VBox auditCard = UITheme.createCard(10);
        HBox.setHgrow(auditCard, Priority.ALWAYS);

        BorderPane auditHeader = new BorderPane();
        Label auditTitle = new Label("Recent System Activity & Audit Trail");
        auditTitle.getStyleClass().add("title-medium");
        auditHeader.setLeft(auditTitle);

        Button btnViewAllAudit = UITheme.createSecondaryButton("View Full Audit Log");
        btnViewAllAudit.setOnAction(e -> navigationHandler.accept("ADMIN_AUDIT"));
        auditHeader.setRight(btnViewAllAudit);

        auditTable = new TableView<>(auditData);
        auditTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<AuditLog, String> colActor = new TableColumn<>("Actor");
        colActor.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getActorName() != null ? c.getValue().getActorName() :
            (c.getValue().getActorUserId() != null ? "User #" + c.getValue().getActorUserId() : "System")
        ));

        TableColumn<AuditLog, String> colAction = new TableColumn<>("Action");
        colAction.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getActionType()));

        TableColumn<AuditLog, String> colEntity = new TableColumn<>("Entity");
        colEntity.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEntityType()));

        TableColumn<AuditLog, String> colDetails = new TableColumn<>("Details");
        colDetails.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getActionDetails() != null ? c.getValue().getActionDetails() : ""
        ));

        TableColumn<AuditLog, String> colTime = new TableColumn<>("Timestamp");
        colTime.setCellValueFactory(c -> new SimpleStringProperty(DateUtil.formatTimestamp(c.getValue().getCreatedAt())));

        auditTable.getColumns().addAll(colActor, colAction, colEntity, colDetails, colTime);
        VBox.setVgrow(auditTable, Priority.ALWAYS);

        auditCard.getChildren().addAll(auditHeader, auditTable);

        midRow.getChildren().addAll(chartCard, auditCard);
        centerBox.getChildren().add(midRow);

        setCenter(centerBox);
    }

    public void refreshData() {
        // Query database counts
        int students = userDAO.countByRole(UserRole.STUDENT);
        int recruiters = userDAO.countByRole(UserRole.RECRUITER);
        int jobs = jobDAO.countActiveJobs();
        int apps = applicationDAO.countTotalApplications();

        cardStudents.setValue(students);
        cardRecruiters.setValue(recruiters);
        cardJobs.setValue(jobs);
        cardApps.setValue(apps);

        // Application status breakdown
        ObservableList<PieChart.Data> chartData = FXCollections.observableArrayList();
        int totalAppsCounted = 0;
        for (ApplicationStatus status : ApplicationStatus.values()) {
            int count = applicationDAO.countByStatus(status);
            if (count > 0) {
                totalAppsCounted += count;
                chartData.add(new PieChart.Data(status.getDisplayName() + " (" + count + ")", count));
            }
        }
        if (totalAppsCounted == 0) {
            chartData.add(new PieChart.Data("No Applications", 1));
        }
        statusPieChart.setData(chartData);

        // Recent audit logs
        List<AuditLog> recentLogs = auditLogDAO.getRecentLogs(10);
        auditData.setAll(recentLogs);
    }
}
