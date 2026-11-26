package com.intellihire.view;

import com.intellihire.service.AuthService;
import com.intellihire.view.common.UITheme;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Modern JavaFX Account Registration View.
 * Provides tabbed registration for Student Candidates and Corporate Recruiters.
 */
public class RegistrationView extends BorderPane {

    private final Stage stage;
    private final AuthService authService = new AuthService();

    // Student fields
    private TextField txtStudentName;
    private TextField txtStudentEmail;
    private PasswordField txtStudentPass;
    private TextField txtStudentPhone;
    private TextField txtStudentEdu;
    private TextField txtStudentGrad;

    // Recruiter fields
    private TextField txtRecruiterName;
    private TextField txtRecruiterEmail;
    private PasswordField txtRecruiterPass;
    private TextField txtRecruiterCompany;
    private TextField txtRecruiterDesig;
    private TextField txtRecruiterWeb;

    public RegistrationView(Stage stage) {
        this.stage = stage;
        getStyleClass().add("root");
        initUI();
    }

    private void initUI() {
        // Header Banner
        VBox topBanner = new VBox(4);
        topBanner.setPadding(new Insets(20, 24, 20, 24));
        topBanner.setStyle("-fx-background-color: #0F172A; -fx-border-color: #1E293B; -fx-border-width: 0 0 1 0;");

        Label brandTitle = new Label("Create an Account");
        brandTitle.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF;");

        Label brandSub = new Label("Join IntelliHire as a Student Candidate or Corporate Recruiter.");
        brandSub.setStyle("-fx-font-size: 12px; -fx-text-fill: #94A3B8;");

        topBanner.getChildren().addAll(brandTitle, brandSub);
        setTop(topBanner);

        // Center TabPane
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab studentTab = new Tab("Student Registration", createStudentForm());
        Tab recruiterTab = new Tab("Recruiter Registration", createRecruiterForm());

        tabPane.getTabs().addAll(studentTab, recruiterTab);
        setCenter(tabPane);

        // Footer Link to Login
        HBox footer = new HBox(6);
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(14, 20, 14, 20));
        footer.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E2E8F0; -fx-border-width: 1 0 0 0;");

        Label lblHave = new Label("Already registered?");
        lblHave.setStyle("-fx-text-fill: #64748B;");

        Hyperlink linkLogin = new Hyperlink("Sign In Here");
        linkLogin.setStyle("-fx-text-fill: #2563EB; -fx-font-weight: bold;");
        linkLogin.setOnAction(e -> navigateToLogin());

        footer.getChildren().addAll(lblHave, linkLogin);
        setBottom(footer);
    }

    private VBox createStudentForm() {
        VBox box = new VBox(14);
        box.setPadding(new Insets(20, 32, 20, 32));

        VBox card = UITheme.createCard(12);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);

        txtStudentName = new TextField();
        txtStudentName.setPromptText("John Doe");
        txtStudentEmail = new TextField();
        txtStudentEmail.setPromptText("john@university.edu");
        txtStudentPass = new PasswordField();
        txtStudentPhone = new TextField();
        txtStudentPhone.setPromptText("+1 (555) 000-0000");
        txtStudentEdu = new TextField("B.S. Computer Science");
        txtStudentGrad = new TextField("2026");

        addFormField(grid, 0, "Full Name *:", txtStudentName);
        addFormField(grid, 1, "University / Personal Email *:", txtStudentEmail);
        addFormField(grid, 2, "Password *:", txtStudentPass);
        addFormField(grid, 3, "Phone Number:", txtStudentPhone);
        addFormField(grid, 4, "Degree / Program *:", txtStudentEdu);
        addFormField(grid, 5, "Graduation Year *:", txtStudentGrad);

        Button btnSubmit = UITheme.createPrimaryButton("Register as Student Candidate");
        btnSubmit.setMaxWidth(Double.MAX_VALUE);
        btnSubmit.setPrefHeight(38);
        btnSubmit.setOnAction(e -> handleStudentRegistration());

        card.getChildren().addAll(grid, btnSubmit);
        box.getChildren().add(card);
        return box;
    }

    private VBox createRecruiterForm() {
        VBox box = new VBox(14);
        box.setPadding(new Insets(20, 32, 20, 32));

        VBox card = UITheme.createCard(12);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);

        txtRecruiterName = new TextField();
        txtRecruiterName.setPromptText("Jane Smith");
        txtRecruiterEmail = new TextField();
        txtRecruiterEmail.setPromptText("jane@company.com");
        txtRecruiterPass = new PasswordField();
        txtRecruiterCompany = new TextField();
        txtRecruiterCompany.setPromptText("TechCorp Inc.");
        txtRecruiterDesig = new TextField("Technical Recruiter");
        txtRecruiterWeb = new TextField("https://");

        addFormField(grid, 0, "Full Name *:", txtRecruiterName);
        addFormField(grid, 1, "Work Email *:", txtRecruiterEmail);
        addFormField(grid, 2, "Password *:", txtRecruiterPass);
        addFormField(grid, 3, "Company Name *:", txtRecruiterCompany);
        addFormField(grid, 4, "Designation / Role:", txtRecruiterDesig);
        addFormField(grid, 5, "Company Website:", txtRecruiterWeb);

        Button btnSubmit = UITheme.createPrimaryButton("Register as Corporate Recruiter");
        btnSubmit.setMaxWidth(Double.MAX_VALUE);
        btnSubmit.setPrefHeight(38);
        btnSubmit.setOnAction(e -> handleRecruiterRegistration());

        card.getChildren().addAll(grid, btnSubmit);
        box.getChildren().add(card);
        return box;
    }

    private void addFormField(GridPane grid, int row, String label, TextField field) {
        Label lbl = new Label(label);
        lbl.getStyleClass().add("field-label");
        grid.add(lbl, 0, row);
        grid.add(field, 1, row);
        GridPane.setHgrow(field, Priority.ALWAYS);
    }

    private void handleStudentRegistration() {
        try {
            int gradYear = Integer.parseInt(txtStudentGrad.getText().trim());
            authService.registerStudent(
                txtStudentName.getText().trim(),
                txtStudentEmail.getText().trim(),
                txtStudentPass.getText(),
                txtStudentPhone.getText().trim(),
                txtStudentEdu.getText().trim(),
                gradYear
            );

            UITheme.showInfoAlert(stage, "Registration Success", "Your student account has been created! You may now sign in.");
            navigateToLogin();
        } catch (NumberFormatException nfe) {
            UITheme.showErrorAlert(stage, "Validation Error", "Graduation year must be a valid number (e.g. 2026).");
        } catch (Exception ex) {
            UITheme.showErrorAlert(stage, "Registration Error", ex.getMessage());
        }
    }

    private void handleRecruiterRegistration() {
        try {
            authService.registerRecruiter(
                txtRecruiterName.getText().trim(),
                txtRecruiterEmail.getText().trim(),
                txtRecruiterPass.getText(),
                txtRecruiterCompany.getText().trim(),
                txtRecruiterDesig.getText().trim(),
                txtRecruiterWeb.getText().trim()
            );

            UITheme.showInfoAlert(stage, "Registration Success", "Your recruiter account has been created! You may now sign in.");
            navigateToLogin();
        } catch (Exception ex) {
            UITheme.showErrorAlert(stage, "Registration Error", ex.getMessage());
        }
    }

    private void navigateToLogin() {
        LoginView loginView = new LoginView(stage);
        Scene scene = new Scene(loginView, 500, 620);
        UITheme.applyTheme(scene);
        stage.setTitle("IntelliHire — Sign In");
        stage.setScene(scene);
        stage.centerOnScreen();
    }
}
