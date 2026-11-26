package com.intellihire.service;

import com.intellihire.dao.ApplicationDAO;
import com.intellihire.dao.AuditLogDAO;
import com.intellihire.dao.JobDAO;
import com.intellihire.dao.NotificationDAO;
import com.intellihire.dao.RecruiterProfileDAO;
import com.intellihire.dao.SkillDAO;
import com.intellihire.dao.StudentProfileDAO;
import com.intellihire.exception.AuthorizationException;
import com.intellihire.exception.ValidationException;
import com.intellihire.model.Application;
import com.intellihire.model.ApplicationStatus;
import com.intellihire.model.ApplicationStatusHistory;
import com.intellihire.model.AuditLog;
import com.intellihire.model.Job;
import com.intellihire.model.JobRequiredSkill;
import com.intellihire.model.MatchResult;
import com.intellihire.model.Notification;
import com.intellihire.model.RecruiterProfile;
import com.intellihire.model.StudentProfile;
import com.intellihire.model.StudentSkill;

import java.util.List;

/**
 * Service managing job applications, match score recording,
 * status lifecycle validation, and automated notifications.
 */
public class ApplicationService {
    private final ApplicationDAO applicationDAO;
    private final JobDAO jobDAO;
    private final SkillDAO skillDAO;
    private final StudentProfileDAO studentProfileDAO;
    private final RecruiterProfileDAO recruiterProfileDAO;
    private final NotificationDAO notificationDAO;
    private final AuditLogDAO auditLogDAO;
    private final JobMatchingService jobMatchingService;
    private final EmailService emailService;

    public ApplicationService() {
        this.applicationDAO = new ApplicationDAO();
        this.jobDAO = new JobDAO();
        this.skillDAO = new SkillDAO();
        this.studentProfileDAO = new StudentProfileDAO();
        this.recruiterProfileDAO = new RecruiterProfileDAO();
        this.notificationDAO = new NotificationDAO();
        this.auditLogDAO = new AuditLogDAO();
        this.jobMatchingService = new JobMatchingService();
        this.emailService = new EmailService();
    }

    /**
     * Submits a job application for a student candidate.
     */
    public Application applyForJob(int studentId, int jobId, int userId)
            throws ValidationException, AuthorizationException {

        Job job = jobDAO.findById(jobId);
        if (job == null) {
            throw new ValidationException("Job listing not found.");
        }

        if (!job.isActive()) {
            throw new ValidationException("This job listing is closed or inactive and cannot accept applications.");
        }

        if (applicationDAO.hasAlreadyApplied(studentId, jobId)) {
            throw new ValidationException("You have already applied for this job listing.");
        }

        // Calculate skill match score at submission time
        List<StudentSkill> studentSkills = skillDAO.getStudentSkills(studentId);
        List<JobRequiredSkill> requiredSkills = jobDAO.getJobRequiredSkills(jobId);
        MatchResult match = jobMatchingService.calculateMatch(studentSkills, requiredSkills);

        Application app = new Application();
        app.setStudentId(studentId);
        app.setJobId(jobId);
        app.setMatchScore(match.getBasicMatchScore());
        app.setApplicationStatus(ApplicationStatus.SUBMITTED);

        Application created = applicationDAO.createApplication(app, userId);

        // 1. Notify Candidate
        StudentProfile applicant = studentProfileDAO.findById(studentId);
        notificationDAO.createNotification(new Notification(
            0, userId, "Application Submitted",
            "Your application for '" + job.getTitle() + "' at " + job.getCompanyName() +
            " was submitted successfully with a match score of " + match.getFormattedScore() + ".",
            false, null
        ));
        if (applicant != null && applicant.getEmail() != null) {
            emailService.sendApplicationSubmittedEmail(
                applicant.getEmail(), applicant.getFullName(),
                job.getTitle(), job.getCompanyName(), match.getFormattedScore()
            );
        }

        // 2. Notify Recruiter
        RecruiterProfile recruiter = recruiterProfileDAO.findById(job.getRecruiterId());
        if (recruiter != null) {
            String candName = applicant != null ? applicant.getFullName() : "A candidate";
            notificationDAO.createNotification(new Notification(
                0, recruiter.getUserId(), "New Candidate Application",
                candName + " applied for '" + job.getTitle() + "' (Match: " + match.getFormattedScore() + ").",
                false, null
            ));
            if (recruiter.getEmail() != null) {
                emailService.sendRecruiterNewApplicantAlert(
                    recruiter.getEmail(), recruiter.getFullName(),
                    candName, job.getTitle(), match.getFormattedScore()
                );
            }
        }

        auditLogDAO.logAction(new AuditLog(
            userId, "APPLY_JOB", "APPLICATION", created.getApplicationId(),
            "Applied to job #" + jobId + " (" + job.getTitle() + ") with score " + match.getFormattedScore()
        ));

        return created;
    }

    /**
     * Updates candidate application status with authorization and state transition validation.
     */
    public void updateApplicationStatus(int applicationId, ApplicationStatus targetStatus,
                                       int recruiterProfileId, int userId, String recruiterNotes)
            throws ValidationException, AuthorizationException {

        Application app = applicationDAO.findById(applicationId);
        if (app == null) {
            throw new ValidationException("Application #" + applicationId + " not found.");
        }

        Job job = jobDAO.findById(app.getJobId());
        if (job == null || job.getRecruiterId() != recruiterProfileId) {
            throw new AuthorizationException("You are not authorized to evaluate applicants for this job opening.");
        }

        ApplicationStatus current = app.getApplicationStatus();
        if (!current.canTransitionTo(targetStatus)) {
            throw new ValidationException(
                "Invalid status transition from " + current.getDisplayName() +
                " to " + targetStatus.getDisplayName() + "."
            );
        }

        applicationDAO.updateApplicationStatus(applicationId, targetStatus, userId, recruiterNotes);

        // Send in-app notification & email to Student
        StudentProfile student = studentProfileDAO.findById(app.getStudentId());
        if (student != null) {
            String title = "Application Update: " + targetStatus.getDisplayName();
            String message = "Your application for " + job.getTitle() + " at " + job.getCompanyName() +
                             " status has been updated to: " + targetStatus.getDisplayName() + ".";
            if (recruiterNotes != null && !recruiterNotes.trim().isEmpty()) {
                message += "\nRecruiter notes: " + recruiterNotes.trim();
            }
            notificationDAO.createNotification(new Notification(0, student.getUserId(), title, message, false, null));

            if (student.getEmail() != null) {
                emailService.sendApplicationStatusUpdateEmail(
                    student.getEmail(), student.getFullName(),
                    job.getTitle(), job.getCompanyName(),
                    targetStatus.getDisplayName(), recruiterNotes
                );
            }
        }

        auditLogDAO.logAction(new AuditLog(
            userId, "UPDATE_APPLICATION_STATUS", "APPLICATION", applicationId,
            "Application status moved to " + targetStatus.name() + " for application #" + applicationId
        ));
    }

    /**
     * Schedules an interview with explicit Date, Time, and Location.
     */
    public void scheduleInterview(int applicationId, java.sql.Timestamp interviewTime, String interviewLocation,
                                  int recruiterProfileId, int userId, String recruiterNotes)
            throws ValidationException, AuthorizationException {

        Application app = applicationDAO.findById(applicationId);
        if (app == null) {
            throw new ValidationException("Application #" + applicationId + " not found.");
        }

        Job job = jobDAO.findById(app.getJobId());
        if (job == null || job.getRecruiterId() != recruiterProfileId) {
            throw new AuthorizationException("You are not authorized to evaluate applicants for this job opening.");
        }

        ApplicationStatus current = app.getApplicationStatus();
        if (!current.canTransitionTo(ApplicationStatus.INTERVIEW)) {
            throw new ValidationException(
                "Invalid status transition from " + current.getDisplayName() +
                " to " + ApplicationStatus.INTERVIEW.getDisplayName() + "."
            );
        }

        applicationDAO.scheduleInterview(applicationId, interviewTime, interviewLocation, userId, recruiterNotes);

        // Send in-app notification & automated email to Student
        StudentProfile student = studentProfileDAO.findById(app.getStudentId());
        if (student != null) {
            String title = "🎉 Interview Scheduled: " + job.getTitle();
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("EEE, MMM dd, yyyy 'at' hh:mm a");
            String formattedTime = interviewTime != null ? sdf.format(interviewTime) : "To be decided";
            String message = "Congratulations! You have been scheduled for an interview for " + job.getTitle() +
                             " at " + job.getCompanyName() + ".\n\n" +
                             "📅 Interview Date & Time: " + formattedTime + "\n" +
                             "📍 Location / Meeting Link: " + (interviewLocation != null && !interviewLocation.isEmpty() ? interviewLocation : "Online / Details provided via email") + "\n";
            if (recruiterNotes != null && !recruiterNotes.trim().isEmpty()) {
                message += "📝 Recruiter Notes: " + recruiterNotes.trim();
            }
            notificationDAO.createNotification(new Notification(0, student.getUserId(), title, message, false, null));

            if (student.getEmail() != null) {
                emailService.sendInterviewScheduledEmail(
                    student.getEmail(), student.getFullName(),
                    job.getTitle(), job.getCompanyName(),
                    formattedTime, interviewLocation, recruiterNotes
                );
            }
        }

        auditLogDAO.logAction(new AuditLog(
            userId, "SCHEDULE_INTERVIEW", "APPLICATION", applicationId,
            "Interview scheduled for candidate #" + app.getStudentId() + " on " + interviewTime
        ));
    }

    public List<Application> getStudentApplications(int studentId) {
        return applicationDAO.findByStudentId(studentId);
    }

    public List<Application> getJobApplicants(int jobId) {
        return applicationDAO.findByJobId(jobId);
    }

    public List<Application> getRecruiterApplications(int recruiterId) {
        return applicationDAO.findByRecruiterId(recruiterId);
    }

    public List<ApplicationStatusHistory> getApplicationHistory(int applicationId) {
        return applicationDAO.getStatusHistory(applicationId);
    }

    public void updateRecruiterNotes(int applicationId, String notes, int userId) {
        applicationDAO.updateRecruiterNotes(applicationId, notes);
        auditLogDAO.logAction(new AuditLog(
            userId, "UPDATE_RECRUITER_NOTES", "APPLICATION", applicationId,
            "Recruiter remarks updated for application #" + applicationId
        ));
    }
}
