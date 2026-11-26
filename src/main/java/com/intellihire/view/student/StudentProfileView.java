package com.intellihire.view.student;

import com.intellihire.dao.StudentProfileDAO;
import com.intellihire.dao.UserDAO;
import com.intellihire.model.StudentProfile;
import com.intellihire.model.User;
import com.intellihire.service.AuthService;
import com.intellihire.util.ValidationUtil;
import com.intellihire.view.common.UITheme;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Modern JavaFX Student Profile Management View.
 * Displays academic profile information and allows updates.
 */
public class StudentProfileView extends BorderPane {

    private final StudentProfile studentProfile;
    private final User currentUser;
    private final java.util.function.Consumer<String> onNameUpdated;
    private final StudentProfileDAO studentProfileDAO = new StudentProfileDAO();
    private final UserDAO userDAO = new UserDAO();
    private final AuthService authService = new AuthService();

    private TextField txtFullName;
    private TextField txtEmail;
    private TextField txtPhone;
    private TextField txtEducation;
    private TextField txtGradYear;
    private TextField txtExpSummary;
    private TextArea txtProfileSummary;

    private PasswordField txtCurrentPassword;
    private PasswordField txtNewPassword;
    private PasswordField txtConfirmPassword;

    public StudentProfileView(StudentProfile studentProfile, User currentUser, java.util.function.Consumer<String> onNameUpdated) {
        this.studentProfile = studentProfile;
        this.currentUser = currentUser;
        this.onNameUpdated = onNameUpdated;

        setPadding(new Insets(24));
        getStyleClass().add("root");
        initUI();
    }

    public StudentProfileView(StudentProfile studentProfile, User currentUser) {
        this(studentProfile, currentUser, null);
    }

    private void initUI() {
        // Top Header
        VBox topHeader = new VBox(4);
        topHeader.setPadding(new Insets(0, 0, 16, 0));

        Label titleLbl = new Label("My Candidate Profile");
        titleLbl.getStyleClass().add("title-large");

        Label subLbl = new Label("Keep your academic credentials and experience up to date for corporate recruiters.");
        subLbl.getStyleClass().add("subtitle");

        topHeader.getChildren().addAll(titleLbl, subLbl);
        setTop(topHeader);

        // Center Form Card
        VBox card = UITheme.createCard(16);
        card.setMaxWidth(700);

        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(12);

        // Full Name
        txtFullName = new TextField(currentUser != null && currentUser.getFullName() != null ? currentUser.getFullName() : "");
        addFormField(grid, 0, "Full Name *:", txtFullName);

        // Email (Read-only)
        txtEmail = new TextField(currentUser != null && currentUser.getEmail() != null ? currentUser.getEmail() : "");
        txtEmail.setEditable(false);
        txtEmail.setStyle("-fx-background-color: #F1F5F9;");
        addFormField(grid, 1, "Email Address (Read-only):", txtEmail);

        // Phone
        txtPhone = new TextField(studentProfile != null && studentProfile.getPhone() != null ? studentProfile.getPhone() : "");
        addFormField(grid, 2, "Phone Number:", txtPhone);

        // Education
        txtEducation = new TextField(studentProfile != null && studentProfile.getEducation() != null ? studentProfile.getEducation() : "");
        addFormField(grid, 3, "Education / Degree *:", txtEducation);

        // Graduation Year
        txtGradYear = new TextField(studentProfile != null && studentProfile.getGraduationYear() > 0 ?
                String.valueOf(studentProfile.getGraduationYear()) : "2026");
        addFormField(grid, 4, "Graduation Year *:", txtGradYear);

        // Experience Summary
        txtExpSummary = new TextField(studentProfile != null && studentProfile.getExperienceSummary() != null ? studentProfile.getExperienceSummary() : "");
        addFormField(grid, 5, "Experience Summary:", txtExpSummary);

        // Profile Bio
        Label lblBio = new Label("Profile Bio / Objective:");
        lblBio.getStyleClass().add("field-label");
        grid.add(lblBio, 0, 6);

        txtProfileSummary = new TextArea(studentProfile != null && studentProfile.getProfileSummary() != null ? studentProfile.getProfileSummary() : "");
        txtProfileSummary.setWrapText(true);
        txtProfileSummary.setPrefRowCount(4);
        grid.add(txtProfileSummary, 1, 6);
        GridPane.setHgrow(txtProfileSummary, Priority.ALWAYS);

        // Save Button
        Button btnSave = UITheme.createPrimaryButton("Save Profile Changes");
        btnSave.setPrefHeight(38);
        btnSave.setOnAction(e -> saveProfile());

        HBox actionRow = new HBox(btnSave);
        actionRow.setAlignment(Pos.CENTER_RIGHT);

        card.getChildren().addAll(grid, actionRow);

        // Security / Change Password Card
        VBox secCard = UITheme.createCard(16);
        secCard.setMaxWidth(700);

        Label secTitle = new Label("Account Security & Password");
        secTitle.getStyleClass().add("title-medium");

        Label secSub = new Label("Update your login password securely using BCrypt hashing.");
        secSub.getStyleClass().add("subtitle");

        GridPane secGrid = new GridPane();
        secGrid.setHgap(16);
        secGrid.setVgap(12);

        txtCurrentPassword = new PasswordField();
        txtCurrentPassword.setPromptText("Enter your current password");
        addFormField(secGrid, 0, "Current Password *:", txtCurrentPassword);

        txtNewPassword = new PasswordField();
        txtNewPassword.setPromptText("At least 6 characters");
        addFormField(secGrid, 1, "New Password *:", txtNewPassword);

        txtConfirmPassword = new PasswordField();
        txtConfirmPassword.setPromptText("Re-type new password");
        addFormField(secGrid, 2, "Confirm Password *:", txtConfirmPassword);

        Button btnChangePass = UITheme.createTealButton("Update Password");
        btnChangePass.setPrefHeight(38);
        btnChangePass.setOnAction(e -> handleChangePassword());

        HBox secActionRow = new HBox(btnChangePass);
        secActionRow.setAlignment(Pos.CENTER_RIGHT);

        secCard.getChildren().addAll(secTitle, secSub, secGrid, secActionRow);

        VBox contentBox = new VBox(20);
        contentBox.getChildren().addAll(card, secCard);

        ScrollPane scrollPane = new ScrollPane(contentBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        setCenter(scrollPane);
    }

    private void handleChangePassword() {
        if (currentUser == null) return;
        String cur = txtCurrentPassword.getText();
        String next = txtNewPassword.getText();
        String confirm = txtConfirmPassword.getText();

        if (cur.isEmpty() || next.isEmpty() || confirm.isEmpty()) {
            UITheme.showErrorAlert(getScene().getWindow(), "Validation Error", "Please fill in all password fields.");
            return;
        }

        if (!next.equals(confirm)) {
            UITheme.showErrorAlert(getScene().getWindow(), "Validation Error", "New passwords do not match.");
            return;
        }

        try {
            authService.changePassword(currentUser.getUserId(), cur, next);
            txtCurrentPassword.clear();
            txtNewPassword.clear();
            txtConfirmPassword.clear();
            UITheme.showInfoAlert(getScene().getWindow(), "Password Updated", "Your account password has been successfully updated!");
        } catch (Exception ex) {
            UITheme.showErrorAlert(getScene().getWindow(), "Error Updating Password", ex.getMessage());
        }
    }

    private void addFormField(GridPane grid, int row, String label, TextField field) {
        Label lbl = new Label(label);
        lbl.getStyleClass().add("field-label");
        grid.add(lbl, 0, row);
        grid.add(field, 1, row);
        GridPane.setHgrow(field, Priority.ALWAYS);
    }

    private String safeGet(TextField tf) {
        return (tf != null && tf.getText() != null) ? tf.getText().trim() : "";
    }

    private String safeGet(TextArea ta) {
        return (ta != null && ta.getText() != null) ? ta.getText().trim() : "";
    }

    private void saveProfile() {
        try {
            String name = safeGet(txtFullName);
            ValidationUtil.validateNotEmpty(name, "Full Name");

            int gradYear = 2026;
            String gradYearStr = safeGet(txtGradYear);
            if (!gradYearStr.isEmpty()) {
                try {
                    gradYear = Integer.parseInt(gradYearStr);
                    ValidationUtil.validateGraduationYear(gradYear);
                } catch (NumberFormatException nfe) {
                    UITheme.showErrorAlert(getScene().getWindow(), "Validation Error", "Graduation year must be a valid number.");
                    return;
                }
            }

            if (currentUser != null) {
                currentUser.setFullName(name);
                userDAO.updateUser(currentUser);
            }

            if (studentProfile != null) {
                studentProfile.setFullName(name);
                studentProfile.setPhone(safeGet(txtPhone));
                studentProfile.setEducation(safeGet(txtEducation));
                studentProfile.setGraduationYear(gradYear);
                studentProfile.setExperienceSummary(safeGet(txtExpSummary));
                studentProfile.setProfileSummary(safeGet(txtProfileSummary));

                studentProfileDAO.updateProfile(studentProfile);
                AuthService.refreshCurrentStudentProfile(studentProfile);
            }

            if (onNameUpdated != null) {
                onNameUpdated.accept(name);
            }

            UITheme.showInfoAlert(getScene().getWindow(), "Profile Updated", "Candidate profile has been successfully updated!");
        } catch (Exception ex) {
            UITheme.showErrorAlert(getScene().getWindow(), "Error Saving Profile", ex.getMessage());
        }
    }
}
