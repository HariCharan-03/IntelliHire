package com.intellihire.view;

import com.intellihire.model.User;
import com.intellihire.service.AuthService;
import com.intellihire.view.common.MainView;
import com.intellihire.view.common.UITheme;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Modern JavaFX Authentication Login View.
 * Provides credentials authentication, input validation, role-based navigation,
 * and quick-fill buttons for demo evaluation.
 */
public class LoginView extends BorderPane {

    private final Stage stage;
    private final AuthService authService = new AuthService();

    private TextField txtEmail;
    private PasswordField txtPassword;
    private Label lblError;

    public LoginView(Stage stage) {
        this.stage = stage;
        getStyleClass().add("root");
        initUI();
    }

    private void initUI() {
        // Top Brand Header Banner
        VBox topBanner = new VBox(4);
        topBanner.setAlignment(Pos.CENTER);
        topBanner.setPadding(new Insets(28, 24, 28, 24));
        topBanner.setStyle("-fx-background-color: #0F172A; -fx-border-color: #1E293B; -fx-border-width: 0 0 1 0;");

        Label brandTitle = new Label("INTELLIHIRE");
        brandTitle.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF; -fx-letter-spacing: 1.5px;");

        Label brandSub = new Label("AI-Powered Recruitment & Job Matching Platform");
        brandSub.setStyle("-fx-font-size: 12px; -fx-text-fill: #94A3B8;");

        topBanner.getChildren().addAll(brandTitle, brandSub);
        setTop(topBanner);

        // Center Form
        VBox centerBox = new VBox(16);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setPadding(new Insets(24, 36, 24, 36));

        VBox formCard = UITheme.createCard(12);
        formCard.setMaxWidth(420);

        Label formTitle = new Label("Sign In to Your Account");
        formTitle.getStyleClass().add("title-medium");

        // Error message banner (hidden by default)
        lblError = new Label();
        lblError.setStyle("-fx-text-fill: #DC2626; -fx-font-size: 12px; -fx-font-weight: bold;");
        lblError.setWrapText(true);
        lblError.setVisible(false);
        lblError.setManaged(false);

        // Email Field
        VBox emailBox = new VBox(4);
        Label lblEmail = new Label("Email Address");
        lblEmail.getStyleClass().add("field-label");
        txtEmail = new TextField("student@university.edu");
        txtEmail.setPromptText("name@example.com");
        emailBox.getChildren().addAll(lblEmail, txtEmail);

        // Password Field
        VBox passBox = new VBox(4);
        Label lblPass = new Label("Password");
        lblPass.getStyleClass().add("field-label");
        txtPassword = new PasswordField();
        txtPassword.setText("student123");
        txtPassword.setPromptText("Enter your password");
        passBox.getChildren().addAll(lblPass, txtPassword);

        // Sign In Button
        Button btnLogin = UITheme.createPrimaryButton("Sign In to Platform");
        btnLogin.setMaxWidth(Double.MAX_VALUE);
        btnLogin.setPrefHeight(40);
        btnLogin.setOnAction(e -> performLogin());

        // Pressing Enter in text/pass field triggers login
        txtEmail.setOnAction(e -> performLogin());
        txtPassword.setOnAction(e -> performLogin());

        formCard.getChildren().addAll(formTitle, lblError, emailBox, passBox, btnLogin);
        centerBox.getChildren().add(formCard);

        // Quick Demo One-Click Fill Card
        VBox demoCard = UITheme.createCard(8);
        demoCard.setMaxWidth(420);
        demoCard.setAlignment(Pos.CENTER);

        Label demoTitle = new Label("Quick Demo Credentials:");
        demoTitle.getStyleClass().add("text-muted");

        HBox demoBtnRow = new HBox(8);
        demoBtnRow.setAlignment(Pos.CENTER);

        Button btnDemoStudent = UITheme.createSecondaryButton("Student");
        btnDemoStudent.setOnAction(e -> {
            txtEmail.setText("student@university.edu");
            txtPassword.setText("student123");
            lblError.setVisible(false);
            lblError.setManaged(false);
        });

        Button btnDemoRecruiter = UITheme.createSecondaryButton("Recruiter");
        btnDemoRecruiter.setOnAction(e -> {
            txtEmail.setText("recruiter@techcorp.com");
            txtPassword.setText("recruiter123");
            lblError.setVisible(false);
            lblError.setManaged(false);
        });

        Button btnDemoAdmin = UITheme.createSecondaryButton("Admin");
        btnDemoAdmin.setOnAction(e -> {
            txtEmail.setText("admin@intellihire.com");
            txtPassword.setText("admin123");
            lblError.setVisible(false);
            lblError.setManaged(false);
        });

        demoBtnRow.getChildren().addAll(btnDemoStudent, btnDemoRecruiter, btnDemoAdmin);
        demoCard.getChildren().addAll(demoTitle, demoBtnRow);
        centerBox.getChildren().add(demoCard);

        setCenter(centerBox);

        // Footer Registration Link
        HBox footer = new HBox(6);
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(14, 20, 14, 20));
        footer.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E2E8F0; -fx-border-width: 1 0 0 0;");

        Label noAccLbl = new Label("Don't have an account yet?");
        noAccLbl.setStyle("-fx-text-fill: #64748B;");

        Hyperlink linkRegister = new Hyperlink("Register Here");
        linkRegister.setStyle("-fx-text-fill: #2563EB; -fx-font-weight: bold;");
        linkRegister.setOnAction(e -> {
            RegistrationView regView = new RegistrationView(stage);
            Scene scene = new Scene(regView, 580, 720);
            UITheme.applyTheme(scene);
            stage.setTitle("IntelliHire — Register New Account");
            stage.setScene(scene);
            stage.centerOnScreen();
        });

        footer.getChildren().addAll(noAccLbl, linkRegister);
        setBottom(footer);
    }

    private void performLogin() {
        String email = txtEmail.getText().trim();
        String pass = txtPassword.getText();

        if (email.isEmpty()) {
            showError("Please enter your email address.");
            return;
        }
        if (pass.isEmpty()) {
            showError("Please enter your password.");
            return;
        }

        try {
            User user = authService.login(email, pass);
            // Successful authentication -> navigate to MainView
            MainView mainView = new MainView(stage, user);
            Scene scene = new Scene(mainView, 1280, 800);
            UITheme.applyTheme(scene);
            stage.setTitle("IntelliHire — " + user.getRole().name() + " (" + user.getFullName() + ")");
            stage.setScene(scene);
            stage.centerOnScreen();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void showError(String msg) {
        lblError.setText(msg);
        lblError.setVisible(true);
        lblError.setManaged(true);
    }
}
