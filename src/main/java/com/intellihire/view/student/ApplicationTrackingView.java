package com.intellihire.view.student;

import com.intellihire.model.Application;
import com.intellihire.model.ApplicationStatusHistory;
import com.intellihire.model.StudentProfile;
import com.intellihire.service.ApplicationService;
import com.intellihire.service.ReportService;
import com.intellihire.util.DateUtil;
import com.intellihire.view.common.UITheme;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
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
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.util.List;

/**
 * Modern JavaFX Application Tracking View.
 * Displays candidate's submitted job applications, lifecycle status badges,
 * audit history timeline modal dialog, and CSV report export.
 */
public class ApplicationTrackingView extends BorderPane {

    private final StudentProfile studentProfile;
    private final ApplicationService applicationService = new ApplicationService();
    private final ReportService reportService = new ReportService();

    private TableView<Application> appsTable;
    private final ObservableList<Application> appsData = FXCollections.observableArrayList();

    public ApplicationTrackingView(StudentProfile studentProfile) {
        this.studentProfile = studentProfile;

        setPadding(new Insets(24));
        getStyleClass().add("root");
        initUI();
        loadApplications();
    }

    private void initUI() {
        // Top Header
        BorderPane topBar = new BorderPane();
        topBar.setPadding(new Insets(0, 0, 16, 0));

        VBox titleBox = new VBox(4);
        Label titleLbl = new Label("Application Status & Pipeline Tracking");
        titleLbl.getStyleClass().add("title-large");

        Label subLbl = new Label("Monitor every recruitment stage from initial submission, recruiter review, to interview and selection.");
        subLbl.getStyleClass().add("subtitle");

        titleBox.getChildren().addAll(titleLbl, subLbl);
        topBar.setLeft(titleBox);

        HBox topActions = new HBox(10);
        topActions.setAlignment(Pos.CENTER_RIGHT);

        Button btnExport = UITheme.createSecondaryButton("📥 Export History (CSV)");
        btnExport.setOnAction(e -> exportToCsv());

        Button btnRefresh = UITheme.createSecondaryButton("Refresh");
        btnRefresh.setOnAction(e -> loadApplications());

        topActions.getChildren().addAll(btnExport, btnRefresh);
        topBar.setRight(topActions);

        setTop(topBar);

        // Center Table Card
        VBox card = UITheme.createCard(10);
        VBox.setVgrow(card, Priority.ALWAYS);

        appsTable = new TableView<>(appsData);
        appsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Application, String> colId = new TableColumn<>("App ID");
        colId.setPrefWidth(80);
        colId.setCellValueFactory(c -> new SimpleStringProperty("#" + c.getValue().getApplicationId()));

        TableColumn<Application, String> colJob = new TableColumn<>("Job Title");
        colJob.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getJobTitle()));

        TableColumn<Application, String> colCompany = new TableColumn<>("Company");
        colCompany.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCompanyName()));

        TableColumn<Application, String> colLocation = new TableColumn<>("Location");
        colLocation.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getJobLocation()));

        TableColumn<Application, String> colMatch = new TableColumn<>("Match Score");
        colMatch.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.1f%%", c.getValue().getMatchScore())));

        TableColumn<Application, String> colStatus = new TableColumn<>("Current Stage");
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getApplicationStatus().name()));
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

        TableColumn<Application, String> colInterview = new TableColumn<>("Interview Scheduled");
        colInterview.setCellValueFactory(c -> {
            Application a = c.getValue();
            if (a.getInterviewTime() != null) {
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("MMM dd, yyyy - hh:mm a");
                return new SimpleStringProperty(sdf.format(a.getInterviewTime()));
            } else if (a.getApplicationStatus() == com.intellihire.model.ApplicationStatus.INTERVIEW) {
                return new SimpleStringProperty("Scheduled (See details)");
            } else {
                return new SimpleStringProperty("—");
            }
        });
        colInterview.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String val, boolean empty) {
                super.updateItem(val, empty);
                if (empty || val == null || "—".equals(val)) {
                    setText(val);
                    setStyle("-fx-text-fill: #94A3B8; -fx-alignment: CENTER;");
                } else {
                    setText("📅 " + val);
                    setStyle("-fx-text-fill: #2563EB; -fx-font-weight: bold; -fx-alignment: CENTER-LEFT;");
                }
            }
        });

        TableColumn<Application, String> colDate = new TableColumn<>("Applied Date");
        colDate.setCellValueFactory(c -> new SimpleStringProperty(DateUtil.formatTimestamp(c.getValue().getAppliedAt())));

        TableColumn<Application, String> colRemarks = new TableColumn<>("Recruiter Remarks / Feedback");
        colRemarks.setPrefWidth(220);
        colRemarks.setCellValueFactory(c -> {
            String notes = c.getValue().getRecruiterNotes();
            return new SimpleStringProperty(notes != null && !notes.trim().isEmpty() ? notes.trim() : "—");
        });
        colRemarks.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String val, boolean empty) {
                super.updateItem(val, empty);
                if (empty || val == null || "—".equals(val)) {
                    setText("—");
                    setStyle("-fx-text-fill: #94A3B8; -fx-alignment: CENTER;");
                } else {
                    setText(val);
                    setStyle("-fx-text-fill: #1E293B; -fx-font-style: italic; -fx-alignment: CENTER-LEFT;");
                }
            }
        });

        appsTable.getColumns().addAll(colId, colJob, colCompany, colLocation, colMatch, colStatus, colInterview, colRemarks, colDate);
        VBox.setVgrow(appsTable, Priority.ALWAYS);

        // Bottom Actions
        HBox bottomBar = new HBox(12);
        bottomBar.setAlignment(Pos.CENTER_RIGHT);
        bottomBar.setPadding(new Insets(10, 0, 0, 0));

        Button btnDownloadPdf = UITheme.createSecondaryButton("📄 Download PDF Summary");
        btnDownloadPdf.setOnAction(e -> exportApplicationPdf());

        Button btnViewTimeline = UITheme.createPrimaryButton("View Stage Timeline & Notes");
        btnViewTimeline.setOnAction(e -> viewStatusHistory());

        bottomBar.getChildren().addAll(btnDownloadPdf, btnViewTimeline);
        card.getChildren().addAll(appsTable, bottomBar);

        setCenter(card);
    }

    public void loadApplications() {
        if (studentProfile == null) return;
        List<Application> list = applicationService.getStudentApplications(studentProfile.getStudentId());
        appsData.setAll(list);
    }

    private void viewStatusHistory() {
        Application selected = appsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UITheme.showInfoAlert(getScene().getWindow(), "Notice", "Please select an application to view its stage history.");
            return;
        }

        List<ApplicationStatusHistory> history = applicationService.getApplicationHistory(selected.getApplicationId());

        Stage dlg = new Stage();
        dlg.initModality(Modality.APPLICATION_MODAL);
        dlg.initOwner(getScene().getWindow());
        dlg.setTitle("Stage Audit Timeline — " + selected.getJobTitle());

        BorderPane dlgRoot = new BorderPane();
        dlgRoot.setPrefSize(580, 440);
        dlgRoot.getStyleClass().add("root");

        VBox dlgHeader = new VBox(4);
        dlgHeader.setPadding(new Insets(16, 20, 16, 20));
        dlgHeader.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E2E8F0; -fx-border-width: 0 0 1 0;");

        Label hTitle = new Label("Lifecycle Audit Trail for Application #" + selected.getApplicationId());
        hTitle.getStyleClass().add("title-medium");

        Label hSub = new Label(selected.getJobTitle() + " at " + selected.getCompanyName());
        hSub.getStyleClass().add("subtitle");

        dlgHeader.getChildren().addAll(hTitle, hSub);
        dlgRoot.setTop(dlgHeader);

        TableView<ApplicationStatusHistory> histTable = new TableView<>(FXCollections.observableArrayList(history));
        histTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<ApplicationStatusHistory, String> colPrev = new TableColumn<>("Previous Stage");
        colPrev.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPreviousStatus() != null ? c.getValue().getPreviousStatus() : "Initial"));

        TableColumn<ApplicationStatusHistory, String> colNew = new TableColumn<>("New Stage");
        colNew.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNewStatus()));

        TableColumn<ApplicationStatusHistory, String> colChanged = new TableColumn<>("Changed At");
        colChanged.setCellValueFactory(c -> new SimpleStringProperty(DateUtil.formatTimestamp(c.getValue().getChangedAt())));

        TableColumn<ApplicationStatusHistory, String> colNotes = new TableColumn<>("Recruiter Notes");
        colNotes.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNotes() != null ? c.getValue().getNotes() : ""));

        histTable.getColumns().addAll(colPrev, colNew, colChanged, colNotes);

        VBox histCard = UITheme.createCard(8);
        histCard.setPadding(new Insets(16));

        VBox statusNoticeBox = new VBox(8);
        statusNoticeBox.setPadding(new Insets(14, 16, 14, 16));

        if (selected.getApplicationStatus() == com.intellihire.model.ApplicationStatus.INTERVIEW || selected.getInterviewTime() != null) {
            statusNoticeBox.setStyle("-fx-background-color: #EFF6FF; -fx-border-color: #93C5FD; -fx-border-width: 1.5; -fx-border-radius: 8; -fx-background-radius: 8;");
            Label intvTitle = new Label("🎉 Interview Invitation Scheduled — Congratulations!");
            intvTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1E40AF;");

            Label intvPara = new Label("Congratulations! You have been selected for an interview for the " + selected.getJobTitle() + " role at " + selected.getCompanyName() + ".");
            intvPara.setStyle("-fx-font-size: 13px; -fx-text-fill: #1E3A8A;");
            intvPara.setWrapText(true);

            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("EEEE, MMMM dd, yyyy 'at' hh:mm a");
            String timeStr = selected.getInterviewTime() != null ? sdf.format(selected.getInterviewTime()) : "Scheduled (Date/time to be finalized)";
            Label intvTime = new Label("📅 Scheduled Time: " + timeStr);
            intvTime.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #1E3A8A;");

            Label intvLoc = new Label("📍 Meeting Link / Venue: " + (selected.getInterviewLocation() != null && !selected.getInterviewLocation().isEmpty() ? selected.getInterviewLocation() : "Online / Video link"));
            intvLoc.setStyle("-fx-font-size: 13px; -fx-text-fill: #2563EB;");

            statusNoticeBox.getChildren().addAll(intvTitle, intvPara, intvTime, intvLoc);

            if (selected.getRecruiterNotes() != null && !selected.getRecruiterNotes().trim().isEmpty()) {
                Label intvNotes = new Label("📝 Recruiter Instructions: " + selected.getRecruiterNotes().trim());
                intvNotes.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155; -fx-font-style: italic;");
                intvNotes.setWrapText(true);
                statusNoticeBox.getChildren().add(intvNotes);
            }
            histCard.getChildren().add(statusNoticeBox);
        } else if (selected.getApplicationStatus() == com.intellihire.model.ApplicationStatus.REJECTED) {
            statusNoticeBox.setStyle("-fx-background-color: #FEF2F2; -fx-border-color: #FCA5A5; -fx-border-width: 1.5; -fx-border-radius: 8; -fx-background-radius: 8;");
            Label rejTitle = new Label("Notice of Application Decision");
            rejTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #991B1B;");

            Label rejPara = new Label("Thank you for your interest in " + selected.getCompanyName() + ". Unfortunately, after thorough evaluation, you have not met our criteria for the " + selected.getJobTitle() + " role at this time. We encourage you to review the skill gap analysis and apply for future openings.");
            rejPara.setStyle("-fx-font-size: 13px; -fx-text-fill: #7F1D1D;");
            rejPara.setWrapText(true);

            statusNoticeBox.getChildren().addAll(rejTitle, rejPara);

            if (selected.getRecruiterNotes() != null && !selected.getRecruiterNotes().trim().isEmpty()) {
                Label rejNotes = new Label("📝 Recruiter Feedback: " + selected.getRecruiterNotes().trim());
                rejNotes.setStyle("-fx-font-size: 12px; -fx-text-fill: #450A0A; -fx-font-style: italic;");
                rejNotes.setWrapText(true);
                statusNoticeBox.getChildren().add(rejNotes);
            }
            histCard.getChildren().add(statusNoticeBox);
        } else if (selected.getApplicationStatus() == com.intellihire.model.ApplicationStatus.SELECTED) {
            statusNoticeBox.setStyle("-fx-background-color: #ECFDF5; -fx-border-color: #6EE7B7; -fx-border-width: 1.5; -fx-border-radius: 8; -fx-background-radius: 8;");
            Label selTitle = new Label("🎊 Congratulations! Offer & Candidate Selection Confirmed");
            selTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #065F46;");

            Label selPara = new Label("Congratulations! You have been selected for the " + selected.getJobTitle() + " position at " + selected.getCompanyName() + "! Our hiring coordinator will contact you with onboarding instructions.");
            selPara.setStyle("-fx-font-size: 13px; -fx-text-fill: #047857;");
            selPara.setWrapText(true);

            statusNoticeBox.getChildren().addAll(selTitle, selPara);

            if (selected.getRecruiterNotes() != null && !selected.getRecruiterNotes().trim().isEmpty()) {
                Label selNotes = new Label("📝 Recruiter Remarks: " + selected.getRecruiterNotes().trim());
                selNotes.setStyle("-fx-font-size: 12px; -fx-text-fill: #064E3B; -fx-font-style: italic;");
                selNotes.setWrapText(true);
                statusNoticeBox.getChildren().add(selNotes);
            }
            histCard.getChildren().add(statusNoticeBox);
        } else if (selected.getRecruiterNotes() != null && !selected.getRecruiterNotes().trim().isEmpty()) {
            statusNoticeBox.setStyle("-fx-background-color: #F8FAFC; -fx-border-color: #CBD5E1; -fx-border-width: 1.5; -fx-border-radius: 8; -fx-background-radius: 8;");
            Label notesTitle = new Label("📝 Recruiter Notes & Evaluation Remarks (" + selected.getApplicationStatus().getDisplayName() + ")");
            notesTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #334155;");

            Label notesBody = new Label(selected.getRecruiterNotes().trim());
            notesBody.setStyle("-fx-font-size: 13px; -fx-text-fill: #1E293B;");
            notesBody.setWrapText(true);

            statusNoticeBox.getChildren().addAll(notesTitle, notesBody);
            histCard.getChildren().add(statusNoticeBox);
        }

        histCard.getChildren().add(histTable);
        VBox.setVgrow(histTable, Priority.ALWAYS);
        dlgRoot.setCenter(histCard);

        HBox dlgFooter = new HBox();
        dlgFooter.setAlignment(Pos.CENTER_RIGHT);
        dlgFooter.setPadding(new Insets(12, 20, 12, 20));
        dlgFooter.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E2E8F0; -fx-border-width: 1 0 0 0;");

        Button btnClose = UITheme.createPrimaryButton("Close");
        btnClose.setOnAction(e -> dlg.close());
        dlgFooter.getChildren().add(btnClose);
        dlgRoot.setBottom(dlgFooter);

        Scene scene = new Scene(dlgRoot);
        UITheme.applyTheme(scene);
        dlg.setScene(scene);
        dlg.showAndWait();
    }

    private void exportToCsv() {
        if (studentProfile == null || appsData.isEmpty()) {
            UITheme.showInfoAlert(getScene().getWindow(), "Notice", "No application records available to export.");
            return;
        }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Applications to CSV");
        chooser.setInitialFileName("my_applications_" + studentProfile.getStudentId() + ".csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files (*.csv)", "*.csv"));

        File target = chooser.showSaveDialog(getScene().getWindow());
        if (target != null) {
            try {
                reportService.exportStudentApplications(studentProfile.getStudentId(), target);
                UITheme.showInfoAlert(
                    getScene().getWindow(),
                    "Export Success",
                    "Applications report successfully exported to:\n" + target.getAbsolutePath()
                );
            } catch (Exception ex) {
                UITheme.showErrorAlert(getScene().getWindow(), "Export Error", ex.getMessage());
            }
        }
    }

    private void exportApplicationPdf() {
        Application selected = appsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UITheme.showInfoAlert(getScene().getWindow(), "Notice", "Please select an application from the table to export PDF summary.");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Application Summary PDF");
        fileChooser.setInitialFileName("IntelliHire_Application_" + selected.getApplicationId() + ".pdf");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Documents (*.pdf)", "*.pdf"));

        File file = fileChooser.showSaveDialog(getScene().getWindow());
        if (file != null) {
            try {
                com.intellihire.service.JobService js = new com.intellihire.service.JobService();
                com.intellihire.service.JobMatchingService ms = new com.intellihire.service.JobMatchingService();
                com.intellihire.dao.SkillDAO sd = new com.intellihire.dao.SkillDAO();
                com.intellihire.model.Job job = js.getJobById(selected.getJobId());
                com.intellihire.model.MatchResult match = ms.calculateMatch(sd.getStudentSkills(studentProfile.getStudentId()), job != null ? job.getRequiredSkills() : null);

                com.intellihire.service.PdfReportService pdfService = new com.intellihire.service.PdfReportService();
                pdfService.generateApplicationSummaryPdf(selected, studentProfile, job, match, file);
                UITheme.showInfoAlert(getScene().getWindow(), "PDF Exported", "Application Summary successfully generated:\n" + file.getName());
            } catch (Exception ex) {
                UITheme.showErrorAlert(getScene().getWindow(), "Export Failed", ex.getMessage());
            }
        }
    }
}
