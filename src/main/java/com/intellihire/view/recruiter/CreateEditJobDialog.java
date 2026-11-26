package com.intellihire.view.recruiter;

import com.intellihire.dao.SkillDAO;
import com.intellihire.model.Job;
import com.intellihire.model.JobRequiredSkill;
import com.intellihire.model.RecruiterProfile;
import com.intellihire.model.Skill;
import com.intellihire.service.JobService;
import com.intellihire.util.DateUtil;
import com.intellihire.view.common.UITheme;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Modern JavaFX Dialog for creating or modifying job listings and configuring required skills.
 */
public class CreateEditJobDialog extends Stage {

    private final RecruiterProfile recruiterProfile;
    private final int userId;
    private final Job existingJob;
    private final Runnable onSuccess;

    private final JobService jobService = new JobService();
    private final SkillDAO skillDAO = new SkillDAO();

    private TextField txtTitle;
    private TextField txtCompany;
    private TextField txtLocation;
    private ComboBox<String> cmbType;
    private ComboBox<String> cmbLevel;
    private Spinner<Integer> spinOpenings;
    private DatePicker dpDeadline;
    private TextArea txtDescription;

    private TableView<JobRequiredSkill> skillsTable;
    private final ObservableList<JobRequiredSkill> skillsData = FXCollections.observableArrayList();

    public CreateEditJobDialog(Window owner, RecruiterProfile recruiterProfile, int userId,
                              Job existingJob, Runnable onSuccess) {
        this.recruiterProfile = recruiterProfile;
        this.userId = userId;
        this.existingJob = existingJob;
        this.onSuccess = onSuccess;

        initModality(Modality.APPLICATION_MODAL);
        initOwner(owner);
        setTitle(existingJob == null ? "Post New Job Opening — IntelliHire" : "Edit Job Opening — " + existingJob.getTitle());

        initUI();
        if (existingJob != null) {
            populateExistingData();
        }
    }

    private void initUI() {
        BorderPane root = new BorderPane();
        root.setPrefSize(780, 720);
        root.getStyleClass().add("root");

        // Header
        VBox header = new VBox(4);
        header.setPadding(new Insets(16, 24, 16, 24));
        header.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E2E8F0; -fx-border-width: 0 0 1 0;");

        Label titleLbl = new Label(existingJob == null ? "Post a New Job Opportunity" : "Edit Job Opportunity");
        titleLbl.getStyleClass().add("title-large");

        Label subLbl = new Label("Define role responsibilities, experience criteria, and weighted skill requirements.");
        subLbl.getStyleClass().add("subtitle");

        header.getChildren().addAll(titleLbl, subLbl);
        root.setTop(header);

        // Center Content Scroll
        VBox content = new VBox(16);
        content.setPadding(new Insets(20, 24, 20, 24));

        // Basic Info Card
        VBox infoCard = UITheme.createCard(12);
        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(10);

        txtTitle = new TextField();
        txtTitle.setPromptText("e.g. Senior Java Backend Engineer");

        txtCompany = new TextField(recruiterProfile != null ? recruiterProfile.getCompanyName() : "");
        txtLocation = new TextField("Remote / Hybrid");

        cmbType = new ComboBox<>(FXCollections.observableArrayList("FULL_TIME", "PART_TIME", "INTERNSHIP", "CONTRACT"));
        cmbType.getSelectionModel().select(0);

        cmbLevel = new ComboBox<>(FXCollections.observableArrayList("ENTRY", "MID", "SENIOR"));
        cmbLevel.getSelectionModel().select(1);

        spinOpenings = new Spinner<>(1, 100, 1);
        spinOpenings.setEditable(true);

        dpDeadline = new DatePicker(LocalDate.now().plusMonths(1));

        addGridRow(grid, 0, "Job Title *:", txtTitle);
        addGridRow(grid, 1, "Company Name *:", txtCompany);
        addGridRow(grid, 2, "Location:", txtLocation);

        HBox typeLevelBox = new HBox(12, cmbType, cmbLevel);
        addGridRow(grid, 3, "Type & Level *:", typeLevelBox);

        HBox openDeadBox = new HBox(12, spinOpenings, dpDeadline);
        addGridRow(grid, 4, "Openings & Deadline *:", openDeadBox);

        txtDescription = new TextArea();
        txtDescription.setPromptText("Job overview, responsibilities, qualification notes...");
        txtDescription.setWrapText(true);
        txtDescription.setPrefRowCount(3);
        addGridRow(grid, 5, "Job Description:", txtDescription);

        infoCard.getChildren().add(grid);
        content.getChildren().add(infoCard);

        // Required Skills Card
        VBox skillsCard = UITheme.createCard(10);

        BorderPane skillsTop = new BorderPane();
        Label sTitle = new Label("Required Technical Skills & Importance Weighting");
        sTitle.getStyleClass().add("title-small");
        skillsTop.setLeft(sTitle);

        HBox sActions = new HBox(8);
        Button btnAddSkill = UITheme.createSecondaryButton("+ Add Required Skill");
        btnAddSkill.setOnAction(e -> promptAddRequiredSkill());

        Button btnRemoveSkill = UITheme.createSecondaryButton("Remove Selected");
        btnRemoveSkill.setOnAction(e -> {
            JobRequiredSkill sel = skillsTable.getSelectionModel().getSelectedItem();
            if (sel != null) skillsData.remove(sel);
        });

        sActions.getChildren().addAll(btnAddSkill, btnRemoveSkill);
        skillsTop.setRight(sActions);

        // Skills TableView
        skillsTable = new TableView<>(skillsData);
        skillsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        skillsTable.setPrefHeight(180);

        TableColumn<JobRequiredSkill, String> colSName = new TableColumn<>("Skill Name");
        colSName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSkillName()));

        TableColumn<JobRequiredSkill, String> colSWeight = new TableColumn<>("Weight (1.0 - 2.0)");
        colSWeight.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.1f", c.getValue().getImportanceWeight())));

        TableColumn<JobRequiredSkill, String> colSMandatory = new TableColumn<>("Mandatory?");
        colSMandatory.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isMandatory() ? "YES" : "NO"));

        skillsTable.getColumns().addAll(colSName, colSWeight, colSMandatory);

        skillsCard.getChildren().addAll(skillsTop, skillsTable);
        content.getChildren().add(skillsCard);

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        root.setCenter(scroll);

        // Footer Actions
        HBox footer = new HBox(12);
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.setPadding(new Insets(14, 24, 14, 24));
        footer.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E2E8F0; -fx-border-width: 1 0 0 0;");

        Button btnCancel = UITheme.createSecondaryButton("Cancel");
        btnCancel.setOnAction(e -> close());

        Button btnSave = UITheme.createPrimaryButton(existingJob == null ? "Publish Job Opening" : "Save Changes");
        btnSave.setOnAction(e -> saveJob());

        footer.getChildren().addAll(btnCancel, btnSave);
        root.setBottom(footer);

        Scene scene = new Scene(root);
        UITheme.applyTheme(scene);
        setScene(scene);
    }

    private void addGridRow(GridPane grid, int row, String label, javafx.scene.Node node) {
        Label l = new Label(label);
        l.getStyleClass().add("field-label");
        grid.add(l, 0, row);
        grid.add(node, 1, row);
        GridPane.setHgrow(node, Priority.ALWAYS);
    }

    private void populateExistingData() {
        txtTitle.setText(existingJob.getTitle());
        txtCompany.setText(existingJob.getCompanyName());
        txtLocation.setText(existingJob.getLocation());
        cmbType.getSelectionModel().select(existingJob.getEmploymentType());
        cmbLevel.getSelectionModel().select(existingJob.getExperienceLevel());
        spinOpenings.getValueFactory().setValue(existingJob.getOpenings());
        if (existingJob.getDeadline() != null) {
            dpDeadline.setValue(existingJob.getDeadline().toLocalDate());
        }
        txtDescription.setText(existingJob.getDescription());
        skillsData.setAll(existingJob.getRequiredSkills());
    }

    private void promptAddRequiredSkill() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Add Required Skill");
        dialog.setHeaderText("Add Skill Requirement");
        dialog.setContentText("Enter skill name (e.g. Java, Spring Boot, MySQL):");

        Optional<String> res = dialog.showAndWait();
        res.ifPresent(name -> {
            String trimmed = name.trim();
            if (!trimmed.isEmpty()) {
                Skill canonical = skillDAO.findOrCreateSkill(trimmed, "Technical");
                JobRequiredSkill jrs = new JobRequiredSkill(0, canonical.getSkillId(), 1.0, true);
                jrs.setSkillName(canonical.getSkillName());
                skillsData.add(jrs);
            }
        });
    }

    private void saveJob() {
        String title = txtTitle.getText().trim();
        String company = txtCompany.getText().trim();
        String loc = txtLocation.getText().trim();
        String type = cmbType.getValue();
        String level = cmbLevel.getValue();
        int openings = spinOpenings.getValue();
        LocalDate dl = dpDeadline.getValue();
        String desc = txtDescription.getText().trim();

        if (title.isEmpty() || company.isEmpty()) {
            UITheme.showErrorAlert(this, "Validation Error", "Please specify both Job Title and Company Name.");
            return;
        }

        try {
            Job job = existingJob != null ? existingJob : new Job();
            if (existingJob == null && recruiterProfile != null) {
                job.setRecruiterId(recruiterProfile.getRecruiterId());
            }
            job.setTitle(title);
            job.setCompanyName(company);
            job.setLocation(loc);
            job.setEmploymentType(type);
            job.setExperienceLevel(level);
            job.setOpenings(openings);
            if (dl != null) {
                job.setDeadline(Date.valueOf(dl));
            }
            job.setDescription(desc);
            job.setRequiredSkills(new ArrayList<>(skillsData));

            if (existingJob == null) {
                jobService.createJob(job, new ArrayList<>(skillsData), userId);
                UITheme.showInfoAlert(this, "Success", "Job opening created successfully!");
            } else {
                jobService.updateJob(job, new ArrayList<>(skillsData), recruiterProfile != null ? recruiterProfile.getRecruiterId() : 0, userId);
                UITheme.showInfoAlert(this, "Success", "Job opening updated successfully!");
            }

            if (onSuccess != null) onSuccess.run();
            close();
        } catch (Exception ex) {
            UITheme.showErrorAlert(this, "Error Saving Job", ex.getMessage());
        }
    }
}
