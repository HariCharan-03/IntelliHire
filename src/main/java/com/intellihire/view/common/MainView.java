package com.intellihire.view.common;

import com.intellihire.model.RecruiterProfile;
import com.intellihire.model.StudentProfile;
import com.intellihire.model.User;
import com.intellihire.model.UserRole;
import com.intellihire.service.AuthService;
import com.intellihire.view.LoginView;
import com.intellihire.view.admin.AdminDashboardView;
import com.intellihire.view.admin.JobAdministrationView;
import com.intellihire.view.admin.SystemAuditView;
import com.intellihire.view.admin.UserManagementView;
import com.intellihire.view.recruiter.ApplicantManagementView;
import com.intellihire.view.recruiter.JobManagementView;
import com.intellihire.view.recruiter.RecruiterDashboardView;
import com.intellihire.view.student.ApplicationTrackingView;
import com.intellihire.view.student.JobListingsView;
import com.intellihire.view.student.ResumeManagementView;
import com.intellihire.view.student.StudentDashboardView;
import com.intellihire.view.student.StudentProfileView;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.Map;

/**
 * Main JavaFX Application Shell View.
 * Organizes NavigationSidebar on the left and dynamic StackPane content in the center.
 */
public class MainView extends BorderPane {

    private final Stage stage;
    private final User currentUser;
    private NavigationSidebar sidebar;
    private final StackPane contentStack = new StackPane();
    private final Map<String, Node> viewMap = new HashMap<>();

    // Cached views for refresh triggers
    private StudentDashboardView studentDashboard;
    private ResumeManagementView studentResume;
    private JobListingsView studentJobs;
    private ApplicationTrackingView studentApps;
    private StudentProfileView studentProfile;

    private RecruiterDashboardView recruiterDashboard;
    private JobManagementView recruiterJobs;
    private ApplicantManagementView recruiterApplicants;

    private AdminDashboardView adminDashboard;
    private UserManagementView adminUsers;
    private JobAdministrationView adminJobs;
    private SystemAuditView adminAudit;

    public MainView(Stage stage, User user) {
        this.stage = stage;
        this.currentUser = user;

        getStyleClass().add("root");
        initUI();
    }

    private void initUI() {
        // 1. Navigation Sidebar
        sidebar = new NavigationSidebar(currentUser, this::showRoute, this::logout);
        setLeft(sidebar);

        // 2. Setup Role Views
        StudentProfile sp = AuthService.getCurrentStudentProfile();
        RecruiterProfile rp = AuthService.getCurrentRecruiterProfile();

        if (currentUser.getRole() == UserRole.STUDENT) {
            studentDashboard = new StudentDashboardView(sp, this::showRoute);
            studentProfile = new StudentProfileView(sp, currentUser, this::handleProfileNameUpdated);
            studentResume = new ResumeManagementView(sp, this::handleSkillsUpdated);
            studentJobs = new JobListingsView(sp);
            studentApps = new ApplicationTrackingView(sp);

            registerView("STUDENT_DASHBOARD", studentDashboard);
            registerView("STUDENT_PROFILE", studentProfile);
            registerView("STUDENT_RESUME", studentResume);
            registerView("STUDENT_JOBS", studentJobs);
            registerView("STUDENT_APPLICATIONS", studentApps);

            showRoute("STUDENT_DASHBOARD");
        } else if (currentUser.getRole() == UserRole.RECRUITER) {
            recruiterDashboard = new RecruiterDashboardView(rp, currentUser.getUserId(), this::showRoute);
            recruiterJobs = new JobManagementView(rp, currentUser.getUserId());
            recruiterApplicants = new ApplicantManagementView(rp, currentUser.getUserId());

            registerView("RECRUITER_DASHBOARD", recruiterDashboard);
            registerView("RECRUITER_JOBS", recruiterJobs);
            registerView("RECRUITER_APPLICANTS", recruiterApplicants);

            showRoute("RECRUITER_DASHBOARD");
        } else if (currentUser.getRole() == UserRole.ADMIN) {
            adminDashboard = new AdminDashboardView(this::showRoute);
            adminUsers = new UserManagementView(currentUser.getUserId());
            adminJobs = new JobAdministrationView(currentUser.getUserId());
            adminAudit = new SystemAuditView();

            registerView("ADMIN_DASHBOARD", adminDashboard);
            registerView("ADMIN_USERS", adminUsers);
            registerView("ADMIN_JOBS", adminJobs);
            registerView("ADMIN_AUDIT", adminAudit);

            showRoute("ADMIN_DASHBOARD");
        }

        setCenter(contentStack);
    }

    private void registerView(String key, Node node) {
        node.setVisible(false);
        viewMap.put(key, node);
        contentStack.getChildren().add(node);
    }

    public void showRoute(String routeKey) {
        Node target = viewMap.get(routeKey);
        if (target == null) return;

        // Trigger dynamic refresh where appropriate
        if ("STUDENT_DASHBOARD".equals(routeKey) && studentDashboard != null) {
            studentDashboard.refreshData();
        } else if ("STUDENT_RESUME".equals(routeKey) && studentResume != null) {
            studentResume.loadExistingData();
        } else if ("STUDENT_APPLICATIONS".equals(routeKey) && studentApps != null) {
            studentApps.loadApplications();
        } else if ("STUDENT_JOBS".equals(routeKey) && studentJobs != null) {
            studentJobs.refreshJobs();
        } else if ("RECRUITER_DASHBOARD".equals(routeKey) && recruiterDashboard != null) {
            recruiterDashboard.refreshData();
        } else if ("RECRUITER_JOBS".equals(routeKey) && recruiterJobs != null) {
            recruiterJobs.loadJobs();
        } else if ("RECRUITER_APPLICANTS".equals(routeKey) && recruiterApplicants != null) {
            recruiterApplicants.loadData();
        } else if ("ADMIN_DASHBOARD".equals(routeKey) && adminDashboard != null) {
            adminDashboard.refreshData();
        } else if ("ADMIN_USERS".equals(routeKey) && adminUsers != null) {
            adminUsers.loadUsers();
        } else if ("ADMIN_JOBS".equals(routeKey) && adminJobs != null) {
            adminJobs.loadJobs();
        } else if ("ADMIN_AUDIT".equals(routeKey) && adminAudit != null) {
            adminAudit.loadLogs();
        }

        for (Map.Entry<String, Node> entry : viewMap.entrySet()) {
            entry.getValue().setVisible(entry.getKey().equals(routeKey));
        }
    }

    private void handleSkillsUpdated() {
        if (studentJobs != null) {
            studentJobs.refreshJobs();
        }
        if (studentDashboard != null) {
            studentDashboard.refreshData();
        }
    }

    private void handleProfileNameUpdated(String newName) {
        if (currentUser != null) {
            currentUser.setFullName(newName);
        }
        if (sidebar != null) {
            sidebar.updateUserName(newName);
        }
        if (stage != null && currentUser != null) {
            stage.setTitle("IntelliHire — " + currentUser.getRole().name() + " (" + newName + ")");
        }
        if (studentDashboard != null) {
            studentDashboard.refreshData();
        }
    }

    private void logout() {
        AuthService.logout();
        LoginView loginView = new LoginView(stage);
        Scene scene = new Scene(loginView, 500, 620);
        UITheme.applyTheme(scene);
        stage.setTitle("IntelliHire — Sign In");
        stage.setScene(scene);
        stage.centerOnScreen();
    }
}
