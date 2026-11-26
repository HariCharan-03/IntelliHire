package com.intellihire.view.admin;

import com.intellihire.dao.AuditLogDAO;
import com.intellihire.dao.UserDAO;
import com.intellihire.model.AccountStatus;
import com.intellihire.model.AuditLog;
import com.intellihire.model.User;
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
 * Modern JavaFX User Management View for System Administrators.
 * Displays registered accounts, toggles access states, and exports user data to CSV.
 */
public class UserManagementView extends BorderPane {

    private final int adminUserId;
    private final UserDAO userDAO = new UserDAO();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();
    private final ReportService reportService = new ReportService();

    private TableView<User> usersTable;
    private final ObservableList<User> usersData = FXCollections.observableArrayList();

    public UserManagementView(int adminUserId) {
        this.adminUserId = adminUserId;

        setPadding(new Insets(24));
        getStyleClass().add("root");
        initUI();
        loadUsers();
    }

    private void initUI() {
        // Top Header
        BorderPane topBar = new BorderPane();
        topBar.setPadding(new Insets(0, 0, 16, 0));

        VBox titleBox = new VBox(4);
        Label titleLbl = new Label("User Accounts Governance");
        titleLbl.getStyleClass().add("title-large");

        Label subLbl = new Label("Inspect registered candidate, recruiter, and administrator profiles and manage access states.");
        subLbl.getStyleClass().add("subtitle");

        titleBox.getChildren().addAll(titleLbl, subLbl);
        topBar.setLeft(titleBox);

        HBox topActions = new HBox(10);
        topActions.setAlignment(Pos.CENTER_RIGHT);

        Button btnExport = UITheme.createSecondaryButton("📥 Export Users (CSV)");
        btnExport.setOnAction(e -> exportToCsv());

        Button btnRefresh = UITheme.createSecondaryButton("Refresh");
        btnRefresh.setOnAction(e -> loadUsers());

        topActions.getChildren().addAll(btnExport, btnRefresh);
        topBar.setRight(topActions);

        setTop(topBar);

        // Center Table Card
        VBox card = UITheme.createCard(10);
        VBox.setVgrow(card, Priority.ALWAYS);

        usersTable = new TableView<>(usersData);
        usersTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<User, String> colId = new TableColumn<>("User ID");
        colId.setPrefWidth(80);
        colId.setCellValueFactory(c -> new SimpleStringProperty("#" + c.getValue().getUserId()));

        TableColumn<User, String> colName = new TableColumn<>("Full Name");
        colName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFullName()));

        TableColumn<User, String> colEmail = new TableColumn<>("Email Address");
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));

        TableColumn<User, String> colRole = new TableColumn<>("Account Role");
        colRole.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRole().name()));

        TableColumn<User, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAccountStatus().name()));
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

        TableColumn<User, String> colDate = new TableColumn<>("Created At");
        colDate.setCellValueFactory(c -> new SimpleStringProperty(DateUtil.formatTimestamp(c.getValue().getCreatedAt())));

        usersTable.getColumns().addAll(colId, colName, colEmail, colRole, colStatus, colDate);
        VBox.setVgrow(usersTable, Priority.ALWAYS);

        // Bottom Actions
        HBox bottomBar = new HBox(12);
        bottomBar.setAlignment(Pos.CENTER_RIGHT);
        bottomBar.setPadding(new Insets(10, 0, 0, 0));

        Button btnToggle = UITheme.createPrimaryButton("Toggle Account Access (Active / Inactive)");
        btnToggle.setOnAction(e -> toggleUserStatus());

        bottomBar.getChildren().add(btnToggle);
        card.getChildren().addAll(usersTable, bottomBar);

        setCenter(card);
    }

    public void loadUsers() {
        List<User> list = userDAO.findAllUsers();
        usersData.setAll(list);
    }

    private void toggleUserStatus() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UITheme.showInfoAlert(getScene().getWindow(), "Notice", "Please select a user account to toggle status.");
            return;
        }

        if (selected.getUserId() == adminUserId) {
            UITheme.showErrorAlert(getScene().getWindow(), "Action Denied", "You cannot deactivate your own administrative account.");
            return;
        }

        AccountStatus newStatus = selected.getAccountStatus() == AccountStatus.ACTIVE ?
                AccountStatus.INACTIVE : AccountStatus.ACTIVE;

        boolean confirm = UITheme.showConfirmDialog(
            getScene().getWindow(),
            "Confirm Status Change",
            "Change account status for " + selected.getFullName() + " (" + selected.getEmail() + ") to " + newStatus + "?"
        );

        if (confirm) {
            selected.setAccountStatus(newStatus);
            userDAO.updateUser(selected);

            auditLogDAO.logAction(new AuditLog(
                adminUserId,
                "USER_STATUS_CHANGE",
                "USER",
                selected.getUserId(),
                "Changed status of user " + selected.getEmail() + " to " + newStatus
            ));

            loadUsers();
            UITheme.showInfoAlert(getScene().getWindow(), "Success", "User account status updated to " + newStatus);
        }
    }

    private void exportToCsv() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Users to CSV");
        chooser.setInitialFileName("platform_users.csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files (*.csv)", "*.csv"));

        File target = chooser.showSaveDialog(getScene().getWindow());
        if (target != null) {
            try {
                reportService.exportAdminUsers(target);
                UITheme.showInfoAlert(getScene().getWindow(), "Export Success", "Users report exported to:\n" + target.getAbsolutePath());
            } catch (Exception ex) {
                UITheme.showErrorAlert(getScene().getWindow(), "Export Error", ex.getMessage());
            }
        }
    }
}
