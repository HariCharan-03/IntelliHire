package com.intellihire.view.admin;

import com.intellihire.dao.AuditLogDAO;
import com.intellihire.model.AuditLog;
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
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Modern JavaFX System Audit Log View for Administrators.
 * Displays immutable audit trails tracking authentication, status changes,
 * user updates, and security events with interactive filters.
 */
public class SystemAuditView extends BorderPane {

    private final AuditLogDAO auditLogDAO = new AuditLogDAO();
    private TableView<AuditLog> auditTable;
    private final ObservableList<AuditLog> auditData = FXCollections.observableArrayList();
    private List<AuditLog> allLogs = new ArrayList<>();

    private ComboBox<String> cmbActionFilter;
    private TextField txtSearch;

    public SystemAuditView() {
        setPadding(new Insets(24));
        getStyleClass().add("root");
        initUI();
        loadLogs();
    }

    private void initUI() {
        // Top Header
        BorderPane topBar = new BorderPane();
        topBar.setPadding(new Insets(0, 0, 16, 0));

        VBox titleBox = new VBox(4);
        Label titleLbl = new Label("System Security & Operational Audit Trail");
        titleLbl.getStyleClass().add("title-large");

        Label subLbl = new Label("Immutable record of system authentications, status transitions, job modifications, and administrative events.");
        subLbl.getStyleClass().add("subtitle");

        titleBox.getChildren().addAll(titleLbl, subLbl);
        topBar.setLeft(titleBox);

        HBox topActions = new HBox(10);
        topActions.setAlignment(Pos.CENTER_RIGHT);

        Button btnRefresh = UITheme.createSecondaryButton("Refresh Logs");
        btnRefresh.setOnAction(e -> loadLogs());

        topActions.getChildren().add(btnRefresh);
        topBar.setRight(topActions);

        // Filter Bar Card
        VBox filterCard = UITheme.createCard(8);
        HBox filterRow = new HBox(14);
        filterRow.setAlignment(Pos.CENTER_LEFT);

        Label lblAction = new Label("Action Type:");
        lblAction.getStyleClass().add("field-label");

        cmbActionFilter = new ComboBox<>(FXCollections.observableArrayList(
            "ALL ACTIONS", "LOGIN", "APPLY_JOB", "SCHEDULE_INTERVIEW",
            "UPDATE_APPLICATION_STATUS", "CHANGE_PASSWORD", "REGISTER_STUDENT",
            "REGISTER_RECRUITER", "ADMIN_TOGGLE_USER_STATUS", "ADMIN_CLOSE_JOB"
        ));
        cmbActionFilter.getSelectionModel().select(0);
        cmbActionFilter.setOnAction(e -> applyFilters());

        Label lblSearch = new Label("Search Logs:");
        lblSearch.getStyleClass().add("field-label");

        txtSearch = new TextField();
        txtSearch.setPromptText("Filter by actor, details, or ID...");
        txtSearch.setPrefWidth(260);
        txtSearch.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());

        filterRow.getChildren().addAll(lblAction, cmbActionFilter, lblSearch, txtSearch);
        filterCard.getChildren().add(filterRow);

        VBox topHeaderContainer = new VBox(12);
        topHeaderContainer.getChildren().addAll(topBar, filterCard);
        setTop(topHeaderContainer);

        // Center Table Card
        VBox card = UITheme.createCard(10);
        VBox.setVgrow(card, Priority.ALWAYS);

        auditTable = new TableView<>(auditData);
        auditTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<AuditLog, String> colId = new TableColumn<>("Log ID");
        colId.setPrefWidth(80);
        colId.setCellValueFactory(c -> new SimpleStringProperty("#" + c.getValue().getAuditId()));

        TableColumn<AuditLog, String> colActor = new TableColumn<>("Actor");
        colActor.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getActorName() != null ? c.getValue().getActorName() :
            (c.getValue().getActorUserId() != null ? "User #" + c.getValue().getActorUserId() : "System")
        ));

        TableColumn<AuditLog, String> colAction = new TableColumn<>("Action Type");
        colAction.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getActionType()));

        TableColumn<AuditLog, String> colEntity = new TableColumn<>("Entity");
        colEntity.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEntityType()));

        TableColumn<AuditLog, String> colEntityId = new TableColumn<>("Entity ID");
        colEntityId.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getEntityId() != null ? "#" + c.getValue().getEntityId() : "-"
        ));

        TableColumn<AuditLog, String> colDetails = new TableColumn<>("Details");
        colDetails.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getActionDetails() != null ? c.getValue().getActionDetails() : ""
        ));

        TableColumn<AuditLog, String> colTime = new TableColumn<>("Timestamp");
        colTime.setCellValueFactory(c -> new SimpleStringProperty(DateUtil.formatTimestamp(c.getValue().getCreatedAt())));

        auditTable.getColumns().addAll(colId, colActor, colAction, colEntity, colEntityId, colDetails, colTime);
        VBox.setVgrow(auditTable, Priority.ALWAYS);

        card.getChildren().add(auditTable);
        setCenter(card);
    }

    public void loadLogs() {
        allLogs = auditLogDAO.getRecentLogs(150);
        applyFilters();
    }

    private void applyFilters() {
        if (allLogs == null) return;
        String action = cmbActionFilter != null ? cmbActionFilter.getValue() : "ALL ACTIONS";
        String query = txtSearch != null ? txtSearch.getText().trim().toLowerCase() : "";

        List<AuditLog> filtered = allLogs.stream().filter(log -> {
            if (action != null && !action.equals("ALL ACTIONS") && !log.getActionType().equalsIgnoreCase(action)) {
                return false;
            }
            if (!query.isEmpty()) {
                boolean actorMatch = log.getActorName() != null && log.getActorName().toLowerCase().contains(query);
                boolean detailMatch = log.getActionDetails() != null && log.getActionDetails().toLowerCase().contains(query);
                boolean idMatch = String.valueOf(log.getAuditId()).contains(query);
                boolean entityMatch = log.getEntityType() != null && log.getEntityType().toLowerCase().contains(query);
                if (!actorMatch && !detailMatch && !idMatch && !entityMatch) {
                    return false;
                }
            }
            return true;
        }).collect(Collectors.toList());

        auditData.setAll(filtered);
    }
}
