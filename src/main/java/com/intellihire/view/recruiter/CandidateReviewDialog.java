package com.intellihire.view.recruiter;

import com.intellihire.dao.ResumeDAO;
import com.intellihire.dao.SkillDAO;
import com.intellihire.dao.StudentProfileDAO;
import com.intellihire.model.Application;
import com.intellihire.model.ApplicationStatus;
import com.intellihire.model.Job;
import com.intellihire.model.MatchResult;
import com.intellihire.model.Resume;
import com.intellihire.model.StudentProfile;
import com.intellihire.model.StudentSkill;
import com.intellihire.service.ApplicationService;
import com.intellihire.service.JobMatchingService;
import com.intellihire.service.JobService;
import com.intellihire.view.common.UITheme;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.collections.FXCollections;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.sql.Timestamp;
import javafx.stage.FileChooser;
import java.io.File;
import java.util.List;

/**
 * Modern JavaFX Candidate Review & Evaluation Dialog.
 * Displays candidate resume text, skills compatibility breakdown,
 * evaluation notes input, and stage transition controls.
 */
public class CandidateReviewDialog extends Stage {

    private final Application application;
    private final int recruiterProfileId;
    private final int userId;
    private final Runnable onUpdatedCallback;

    private final ApplicationService applicationService = new ApplicationService();
    private final StudentProfileDAO studentProfileDAO = new StudentProfileDAO();
    private final ResumeDAO resumeDAO = new ResumeDAO();
    private final SkillDAO skillDAO = new SkillDAO();
    private final JobService jobService = new JobService();
    private final JobMatchingService matchingService = new JobMatchingService();

    private Label lblStatusBadge;
    private TextArea txtNotes;
    private Button btnReview;
    private Button btnShortlist;
    private Button btnInterview;
    private Button btnSelect;
    private Button btnReject;

    public CandidateReviewDialog(Window owner, Application application, int recruiterProfileId,
                                int userId, Runnable onUpdatedCallback) {
        this.application = application;
        this.recruiterProfileId = recruiterProfileId;
        this.userId = userId;
        this.onUpdatedCallback = onUpdatedCallback;

        initModality(Modality.APPLICATION_MODAL);
        initOwner(owner);
        setTitle("Candidate Evaluation — " + application.getStudentName());

        initUI();
        updateActionButtons();
    }

    private void initUI() {
        BorderPane root = new BorderPane();
        root.setPrefSize(920, 740);
        root.getStyleClass().add("root");

        // Top Header
        BorderPane header = new BorderPane();
        header.setPadding(new Insets(16, 24, 16, 24));
        header.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E2E8F0; -fx-border-width: 0 0 1 0;");

        VBox titleBox = new VBox(4);
        Label nameLbl = new Label(application.getStudentName() + " — Applicant Evaluation");
        nameLbl.getStyleClass().add("title-large");

        Label jobLbl = new Label("Applying for: " + application.getJobTitle() + " | Match Score: " + String.format("%.1f%%", application.getMatchScore()));
        jobLbl.setStyle("-fx-font-size: 13px; -fx-text-fill: #2563EB; -fx-font-weight: bold;");

        titleBox.getChildren().addAll(nameLbl, jobLbl);
        header.setLeft(titleBox);

        lblStatusBadge = UITheme.createStatusBadge(application.getApplicationStatus().name());
        HBox badgeBox = new HBox(lblStatusBadge);
        badgeBox.setAlignment(Pos.CENTER_RIGHT);
        header.setRight(badgeBox);

        root.setTop(header);

        // Center SplitPane: Left = Profile & Skills, Right = Resume & Evaluation Notes
        SplitPane split = new SplitPane();
        split.setStyle("-fx-box-border: transparent; -fx-background-color: transparent;");

        // Left Container
        VBox leftBox = new VBox(14);
        leftBox.setPadding(new Insets(16));

        // Candidate Profile Card
        VBox profCard = UITheme.createCard(8);
        Label profTitle = new Label("Candidate Details");
        profTitle.getStyleClass().add("title-small");

        StudentProfile sp = studentProfileDAO.findById(application.getStudentId());
        GridPane pGrid = new GridPane();
        pGrid.setHgap(10);
        pGrid.setVgap(6);

        pGrid.add(createLabel("Email:"), 0, 0);
        pGrid.add(new Label(sp != null ? sp.getEmail() : application.getStudentEmail()), 1, 0);

        pGrid.add(createLabel("Phone:"), 0, 1);
        pGrid.add(new Label(sp != null && sp.getPhone() != null ? sp.getPhone() : "N/A"), 1, 1);

        pGrid.add(createLabel("Education:"), 0, 2);
        pGrid.add(new Label(sp != null && sp.getEducation() != null ? sp.getEducation() : "N/A"), 1, 2);

        pGrid.add(createLabel("Graduation:"), 0, 3);
        pGrid.add(new Label(sp != null && sp.getGraduationYear() > 0 ? String.valueOf(sp.getGraduationYear()) : "N/A"), 1, 3);

        pGrid.add(createLabel("Experience:"), 0, 4);
        pGrid.add(new Label(sp != null && sp.getExperienceSummary() != null ? sp.getExperienceSummary() : "N/A"), 1, 4);

        profCard.getChildren().addAll(profTitle, pGrid);
        leftBox.getChildren().add(profCard);

        // Skills Breakdown Card
        Job job = jobService.getJobById(application.getJobId());
        List<StudentSkill> candSkills = skillDAO.getStudentSkills(application.getStudentId());
        MatchResult match = matchingService.calculateMatch(candSkills, job != null ? job.getRequiredSkills() : null);

        VBox skillsCard = UITheme.createCard(10);
        Label skTitle = new Label("Skill Overlap Breakdown");
        skTitle.getStyleClass().add("title-small");

        Label lblMatched = new Label("Matched Skills (" + match.getMatchedSkills().size() + "):");
        lblMatched.setStyle("-fx-font-weight: bold; -fx-text-fill: #166534;");
        FlowPane matchedFlow = new FlowPane(6, 6);
        for (String s : match.getMatchedSkills()) {
            Label chip = new Label(s);
            chip.getStyleClass().addAll("skill-chip", "skill-chip-matched");
            matchedFlow.getChildren().add(chip);
        }

        Label lblMissing = new Label("Missing Skills (" + match.getMissingSkills().size() + "):");
        lblMissing.setStyle("-fx-font-weight: bold; -fx-text-fill: #991B1B;");
        FlowPane missingFlow = new FlowPane(6, 6);
        for (String s : match.getMissingSkills()) {
            Label chip = new Label(s);
            chip.getStyleClass().addAll("skill-chip", "skill-chip-missing");
            missingFlow.getChildren().add(chip);
        }

        skillsCard.getChildren().addAll(skTitle, lblMatched, matchedFlow, lblMissing, missingFlow);
        leftBox.getChildren().add(skillsCard);

        ScrollPane leftScroll = new ScrollPane(leftBox);
        leftScroll.setFitToWidth(true);
        leftScroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        // Right Container
        VBox rightBox = new VBox(14);
        rightBox.setPadding(new Insets(16));

        // Resume Text Card
        VBox resumeCard = UITheme.createCard(8);
        VBox.setVgrow(resumeCard, Priority.ALWAYS);

        Label resTitle = new Label("Candidate Extracted Resume Content");
        resTitle.getStyleClass().add("title-small");

        Resume latestRes = resumeDAO.findLatestByStudentId(application.getStudentId());
        TextArea txtResume = new TextArea(latestRes != null && latestRes.getExtractedText() != null ?
                latestRes.getExtractedText() : "(No text extracted)");
        txtResume.setEditable(false);
        txtResume.setWrapText(true);
        txtResume.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 11px;");
        VBox.setVgrow(txtResume, Priority.ALWAYS);

        resumeCard.getChildren().addAll(resTitle, txtResume);
        rightBox.getChildren().add(resumeCard);

        // Evaluation Notes Card
        VBox notesCard = UITheme.createCard(8);
        Label notesTitle = new Label("Recruiter Evaluation Notes / Decision Remarks:");
        notesTitle.getStyleClass().add("title-small");

        txtNotes = new TextArea(application.getRecruiterNotes() != null ? application.getRecruiterNotes() : "");
        txtNotes.setPromptText("Enter notes, interview feedback, or rationale for this candidate...");
        txtNotes.setWrapText(true);
        txtNotes.setPrefRowCount(3);

        Button btnSaveNotes = UITheme.createSecondaryButton("💾 Save Evaluation Remarks");
        btnSaveNotes.setOnAction(e -> {
            String n = txtNotes.getText().trim();
            try {
                applicationService.updateRecruiterNotes(application.getApplicationId(), n.isEmpty() ? null : n, userId);
                application.setRecruiterNotes(n.isEmpty() ? null : n);
                UITheme.showInfoAlert(this, "Remarks Saved", "Recruiter evaluation remarks saved successfully.");
                if (onUpdatedCallback != null) onUpdatedCallback.run();
            } catch (Exception ex) {
                UITheme.showErrorAlert(this, "Save Failed", ex.getMessage());
            }
        });

        HBox notesActionBox = new HBox(btnSaveNotes);
        notesActionBox.setAlignment(Pos.CENTER_RIGHT);

        notesCard.getChildren().addAll(notesTitle, txtNotes, notesActionBox);
        rightBox.getChildren().add(notesCard);

        split.getItems().addAll(leftScroll, rightBox);
        split.setDividerPositions(0.45);
        root.setCenter(split);

        // Bottom Actions: Status Transitions
        HBox bottomBar = new HBox(10);
        bottomBar.setAlignment(Pos.CENTER_RIGHT);
        bottomBar.setPadding(new Insets(14, 24, 14, 24));
        bottomBar.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E2E8F0; -fx-border-width: 1 0 0 0;");

        btnReview = UITheme.createSecondaryButton("Mark Under Review");
        btnReview.setOnAction(e -> updateStatus(ApplicationStatus.UNDER_REVIEW));

        btnShortlist = UITheme.createTealButton("Shortlist Candidate");
        btnShortlist.setOnAction(e -> updateStatus(ApplicationStatus.SHORTLISTED));

        btnInterview = UITheme.createPrimaryButton("📅 Schedule Interview");
        btnInterview.setOnAction(e -> promptScheduleInterview());

        btnSelect = new Button("✓ Select / Hire");
        btnSelect.setStyle("-fx-background-color: #10B981; -fx-text-fill: #FFFFFF; -fx-font-weight: bold;");
        btnSelect.setOnAction(e -> updateStatus(ApplicationStatus.SELECTED));

        btnReject = UITheme.createDangerButton("Reject");
        btnReject.setOnAction(e -> updateStatus(ApplicationStatus.REJECTED));

        Button btnExportPdf = UITheme.createSecondaryButton("📄 Export PDF");
        btnExportPdf.setOnAction(e -> exportCandidatePdf());

        Button btnClose = UITheme.createSecondaryButton("Close");
        btnClose.setOnAction(e -> close());

        bottomBar.getChildren().addAll(btnExportPdf, btnReview, btnShortlist, btnInterview, btnSelect, btnReject, btnClose);
        root.setBottom(bottomBar);

        Scene scene = new Scene(root);
        UITheme.applyTheme(scene);
        setScene(scene);
    }

    private Label createLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-weight: bold; -fx-text-fill: #475569;");
        return l;
    }

    private void updateActionButtons() {
        ApplicationStatus cur = application.getApplicationStatus();
        btnReview.setDisable(cur == ApplicationStatus.UNDER_REVIEW);
        btnShortlist.setDisable(cur == ApplicationStatus.SHORTLISTED);
        btnInterview.setDisable(cur == ApplicationStatus.INTERVIEW);
        btnSelect.setDisable(cur == ApplicationStatus.SELECTED);
        btnReject.setDisable(cur == ApplicationStatus.REJECTED);
    }

    private void updateStatus(ApplicationStatus targetStatus) {
        String notes = txtNotes.getText().trim();
        boolean confirm = UITheme.showConfirmDialog(
            this,
            "Confirm Status Change",
            "Change candidate status to " + targetStatus.getDisplayName() + "?"
        );

        if (confirm) {
            try {
                applicationService.updateApplicationStatus(
                    application.getApplicationId(),
                    targetStatus,
                    recruiterProfileId,
                    userId,
                    notes.isEmpty() ? null : notes
                );
                application.setApplicationStatus(targetStatus);
                if (!notes.isEmpty()) {
                    application.setRecruiterNotes(notes);
                }
                lblStatusBadge.setText(targetStatus.getDisplayName());
                updateActionButtons();
                UITheme.showInfoAlert(this, "Status Updated", "Candidate successfully updated to " + targetStatus.getDisplayName());
                if (onUpdatedCallback != null) onUpdatedCallback.run();
            } catch (Exception ex) {
                UITheme.showErrorAlert(this, "Update Failed", ex.getMessage());
            }
        }
    }

    private void promptScheduleInterview() {
        Stage schedStage = new Stage();
        schedStage.initModality(Modality.APPLICATION_MODAL);
        schedStage.initOwner(this);
        schedStage.setTitle("Schedule Candidate Interview — " + application.getStudentName());

        VBox root = new VBox(16);
        root.setPadding(new Insets(24));
        root.setPrefWidth(540);
        root.setStyle("-fx-background-color: #FFFFFF;");

        Label title = new Label("📅 Schedule Interview Invitation");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

        Label subtitle = new Label("Specify the interview date, time slot, and meeting link for " + application.getStudentName() + ".");
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748B;");

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(12);

        DatePicker datePicker = new DatePicker(LocalDate.now().plusDays(2));
        datePicker.setPrefWidth(240);

        ComboBox<String> timeCombo = new ComboBox<>(FXCollections.observableArrayList(
            "09:00 AM", "09:30 AM", "10:00 AM", "10:30 AM", "11:00 AM", "11:30 AM",
            "01:00 PM", "01:30 PM", "02:00 PM", "02:30 PM", "03:00 PM", "03:30 PM",
            "04:00 PM", "04:30 PM", "05:00 PM"
        ));
        timeCombo.setValue("10:00 AM");
        timeCombo.setPrefWidth(240);

        TextField txtLocation = new TextField("Google Meet: https://meet.google.com/int-hire-room");
        txtLocation.setPromptText("Meeting URL (e.g. Google Meet link) or Office Conference Room");
        txtLocation.setPrefWidth(350);

        String currentNotes = !txtNotes.getText().trim().isEmpty() ? txtNotes.getText().trim() : (application.getRecruiterNotes() != null ? application.getRecruiterNotes() : "");
        TextArea txtSchedNotes = new TextArea(currentNotes);
        txtSchedNotes.setPromptText("Enter candidate instructions (e.g. Please bring code samples and resume)...");
        txtSchedNotes.setPrefRowCount(3);
        txtSchedNotes.setWrapText(true);

        form.add(createLabel("Interview Date:"), 0, 0);
        form.add(datePicker, 1, 0);

        form.add(createLabel("Time Slot:"), 0, 1);
        form.add(timeCombo, 1, 1);

        form.add(createLabel("Meeting Link / Venue:"), 0, 2);
        form.add(txtLocation, 1, 2);

        form.add(createLabel("Candidate Instructions:"), 0, 3);
        form.add(txtSchedNotes, 1, 3);

        HBox actions = new HBox(12);
        actions.setAlignment(Pos.CENTER_RIGHT);

        Button btnCancel = UITheme.createSecondaryButton("Cancel");
        btnCancel.setOnAction(ev -> schedStage.close());

        Button btnConfirm = UITheme.createPrimaryButton("Confirm & Send Schedule");
        btnConfirm.setOnAction(ev -> {
            LocalDate date = datePicker.getValue();
            if (date == null) {
                UITheme.showErrorAlert(schedStage, "Validation Error", "Please select an interview date.");
                return;
            }

            String timeStr = timeCombo.getValue();
            LocalTime time = LocalTime.of(10, 0);
            try {
                DateTimeFormatter dtf = DateTimeFormatter.ofPattern("hh:mm a");
                time = LocalTime.parse(timeStr, dtf);
            } catch (Exception ignored) {}

            LocalDateTime ldt = LocalDateTime.of(date, time);
            Timestamp ts = Timestamp.valueOf(ldt);

            String loc = txtLocation.getText().trim();
            String schedNotes = txtSchedNotes.getText().trim();
            String mainNotes = txtNotes.getText().trim();
            String finalNotes = !schedNotes.isEmpty() ? schedNotes : (!mainNotes.isEmpty() ? mainNotes : application.getRecruiterNotes());

            try {
                applicationService.scheduleInterview(
                    application.getApplicationId(),
                    ts,
                    loc,
                    recruiterProfileId,
                    userId,
                    (finalNotes != null && !finalNotes.isEmpty()) ? finalNotes : null
                );
                application.setApplicationStatus(ApplicationStatus.INTERVIEW);
                application.setInterviewTime(ts);
                application.setInterviewLocation(loc);
                if (finalNotes != null && !finalNotes.isEmpty()) {
                    application.setRecruiterNotes(finalNotes);
                    txtNotes.setText(finalNotes);
                }
                lblStatusBadge.setText(ApplicationStatus.INTERVIEW.getDisplayName());
                updateActionButtons();
                schedStage.close();
                UITheme.showInfoAlert(this, "Interview Scheduled",
                    "Interview successfully scheduled for " + date + " at " + timeStr + "!\nCandidate notified with date, time, and meeting details.");
                if (onUpdatedCallback != null) onUpdatedCallback.run();
            } catch (Exception ex) {
                UITheme.showErrorAlert(schedStage, "Scheduling Error", ex.getMessage());
            }
        });

        actions.getChildren().addAll(btnCancel, btnConfirm);
        root.getChildren().addAll(title, subtitle, form, actions);

        Scene scene = new Scene(root);
        UITheme.applyTheme(scene);
        schedStage.setScene(scene);
        schedStage.showAndWait();
    }

    private void exportCandidatePdf() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Candidate Evaluation Dossier PDF");
        String safeName = application.getStudentName() != null ? application.getStudentName().replace(" ", "_") : "Candidate";
        fileChooser.setInitialFileName("Candidate_Evaluation_" + safeName + ".pdf");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Documents (*.pdf)", "*.pdf"));

        File file = fileChooser.showSaveDialog(this);
        if (file != null) {
            try {
                String currentNotes = txtNotes.getText().trim();
                if (!currentNotes.isEmpty()) {
                    application.setRecruiterNotes(currentNotes);
                }
                Job job = jobService.getJobById(application.getJobId());
                StudentProfile sp = studentProfileDAO.findById(application.getStudentId());
                List<StudentSkill> candSkills = skillDAO.getStudentSkills(application.getStudentId());
                MatchResult match = matchingService.calculateMatch(candSkills, job != null ? job.getRequiredSkills() : null);

                com.intellihire.service.PdfReportService pdfService = new com.intellihire.service.PdfReportService();
                pdfService.generateApplicationSummaryPdf(application, sp, job, match, file);
                UITheme.showInfoAlert(this, "PDF Exported", "Evaluation dossier successfully saved:\n" + file.getName());
            } catch (Exception ex) {
                UITheme.showErrorAlert(this, "Export Failed", ex.getMessage());
            }
        }
    }
}
