package com.intellihire.view.common;

import com.intellihire.model.User;
import com.intellihire.model.UserRole;
import com.intellihire.service.NotificationService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Modern JavaFX Dark Navy Navigation Sidebar.
 * Displays brand logo, role-tailored navigation items with active indicators,
 * user details, and notification badge counter.
 */
public class NavigationSidebar extends VBox {

    private final User currentUser;
    private final Consumer<String> onNavigate;
    private final Runnable onLogout;
    private final NotificationService notificationService = new NotificationService();

    private final List<Button> navButtons = new ArrayList<>();
    private Button btnNotification;
    private Label lblUserName;

    public NavigationSidebar(User user, Consumer<String> onNavigate, Runnable onLogout) {
        this.currentUser = user;
        this.onNavigate = onNavigate;
        this.onLogout = onLogout;

        getStyleClass().add("sidebar");
        initUI();
    }

    private void initUI() {
        // 1. Brand Header
        VBox brandBox = new VBox(4);
        brandBox.getStyleClass().add("sidebar-header");

        Label brandTitle = new Label("INTELLIHIRE");
        brandTitle.getStyleClass().add("sidebar-brand-title");

        Label brandSub = new Label("Smart Recruitment Platform");
        brandSub.getStyleClass().add("sidebar-brand-sub");

        brandBox.getChildren().addAll(brandTitle, brandSub);
        getChildren().add(brandBox);

        // 2. Navigation Menu
        VBox menuBox = new VBox(6);
        menuBox.setPadding(new Insets(16, 12, 16, 12));
        VBox.setVgrow(menuBox, Priority.ALWAYS);

        if (currentUser.getRole() == UserRole.STUDENT) {
            addNavButton(menuBox, "📊 Overview Dashboard", "STUDENT_DASHBOARD");
            addNavButton(menuBox, "👤 My Profile", "STUDENT_PROFILE");
            addNavButton(menuBox, "📄 Resume & Skills", "STUDENT_RESUME");
            addNavButton(menuBox, "💼 Browse Jobs", "STUDENT_JOBS");
            addNavButton(menuBox, "📁 My Applications", "STUDENT_APPLICATIONS");
        } else if (currentUser.getRole() == UserRole.RECRUITER) {
            addNavButton(menuBox, "📊 Recruiter Dashboard", "RECRUITER_DASHBOARD");
            addNavButton(menuBox, "📋 Job Postings", "RECRUITER_JOBS");
            addNavButton(menuBox, "👥 Candidate Pipeline", "RECRUITER_APPLICANTS");
        } else if (currentUser.getRole() == UserRole.ADMIN) {
            addNavButton(menuBox, "📊 Admin Dashboard", "ADMIN_DASHBOARD");
            addNavButton(menuBox, "👥 User Management", "ADMIN_USERS");
            addNavButton(menuBox, "📋 Job Moderation", "ADMIN_JOBS");
            addNavButton(menuBox, "🔒 System Audit Logs", "ADMIN_AUDIT");
        }

        getChildren().add(menuBox);

        // 3. User Badge & Footer
        VBox footerBox = new VBox(10);
        footerBox.getStyleClass().add("sidebar-footer");

        VBox userDetails = new VBox(2);
        lblUserName = new Label(currentUser.getFullName());
        lblUserName.setStyle("-fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-size: 13px;");

        HBox roleRow = new HBox(6);
        roleRow.setAlignment(Pos.CENTER_LEFT);
        Label userRole = new Label(currentUser.getRole().name() + " ACCOUNT");
        userRole.getStyleClass().add("role-pill");
        roleRow.getChildren().add(userRole);

        userDetails.getChildren().addAll(lblUserName, roleRow);

        // Notifications Button
        btnNotification = new Button("🔔 Notifications");
        btnNotification.setMaxWidth(Double.MAX_VALUE);
        btnNotification.setStyle("-fx-background-color: #334155; -fx-text-fill: #FFFFFF; -fx-alignment: BASELINE_LEFT; -fx-padding: 8 12;");
        updateNotificationCount();
        btnNotification.setOnAction(e -> {
            NotificationDialog dlg = new NotificationDialog(getScene().getWindow(), currentUser.getUserId(), this::updateNotificationCount);
            dlg.showAndWait();
        });

        // Theme Switcher Button
        Button btnTheme = new Button(UITheme.isDarkMode() ? "☀️ Light Mode" : "🌙 Dark Mode");
        btnTheme.setMaxWidth(Double.MAX_VALUE);
        btnTheme.setStyle("-fx-background-color: #334155; -fx-text-fill: #FFFFFF; -fx-alignment: BASELINE_LEFT; -fx-padding: 8 12;");
        btnTheme.setOnAction(e -> {
            UITheme.toggleTheme(getScene());
            btnTheme.setText(UITheme.isDarkMode() ? "☀️ Light Mode" : "🌙 Dark Mode");
        });

        // Sign Out Button
        Button btnLogout = new Button("Sign Out");
        btnLogout.setMaxWidth(Double.MAX_VALUE);
        btnLogout.setStyle("-fx-background-color: #991B1B; -fx-text-fill: #FEE2E2; -fx-font-weight: bold; -fx-padding: 8 12;");
        btnLogout.setOnAction(e -> {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to sign out?", ButtonType.YES, ButtonType.NO);
            confirm.initOwner(getScene().getWindow());
            confirm.setHeaderText(null);
            confirm.setTitle("Confirm Sign Out");
            Optional<ButtonType> res = confirm.showAndWait();
            if (res.isPresent() && res.get() == ButtonType.YES) {
                onLogout.run();
            }
        });

        footerBox.getChildren().addAll(userDetails, btnNotification, btnTheme, btnLogout);
        getChildren().add(footerBox);

        // Activate first button by default
        if (!navButtons.isEmpty()) {
            setActiveButton(navButtons.get(0));
        }
    }

    private void addNavButton(VBox container, String text, String routeKey) {
        Button btn = new Button(text);
        btn.getStyleClass().add("nav-button");
        btn.setMaxWidth(Double.MAX_VALUE);

        btn.setOnAction(e -> {
            setActiveButton(btn);
            onNavigate.accept(routeKey);
        });

        navButtons.add(btn);
        container.getChildren().add(btn);
    }

    public void updateUserName(String newName) {
        if (lblUserName != null && newName != null && !newName.isEmpty()) {
            lblUserName.setText(newName);
        }
    }

    public void setActiveButton(Button activeBtn) {
        for (Button b : navButtons) {
            b.getStyleClass().remove("nav-button-active");
            if (b == activeBtn) {
                b.getStyleClass().add("nav-button-active");
            }
        }
    }

    public void selectRoute(String routeKey) {
        // Can be triggered programmatically to update button active state
    }

    public void updateNotificationCount() {
        int unread = notificationService.getUnreadCount(currentUser.getUserId());
        if (unread > 0) {
            btnNotification.setText("🔔 Notifications (" + unread + " unread)");
            btnNotification.setStyle("-fx-background-color: #2563EB; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-alignment: BASELINE_LEFT; -fx-padding: 8 12; -fx-background-radius: 6;");
        } else {
            btnNotification.setText("🔔 Notifications (0)");
            btnNotification.setStyle("-fx-background-color: #334155; -fx-text-fill: #94A3B8; -fx-alignment: BASELINE_LEFT; -fx-padding: 8 12; -fx-background-radius: 6;");
        }
    }
}
