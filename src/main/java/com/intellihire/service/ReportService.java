package com.intellihire.service;

import com.intellihire.dao.ApplicationDAO;
import com.intellihire.dao.JobDAO;
import com.intellihire.dao.UserDAO;
import com.intellihire.model.Application;
import com.intellihire.model.Job;
import com.intellihire.model.User;
import com.intellihire.util.CsvExporter;
import com.intellihire.util.DateUtil;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for generating comprehensive CSV business and compliance reports.
 * Uses CsvExporter to stream data securely with RFC 4180 escaping and UTF-8.
 */
public class ReportService {
    private final ApplicationDAO applicationDAO = new ApplicationDAO();
    private final JobDAO jobDAO = new JobDAO();
    private final UserDAO userDAO = new UserDAO();

    public void exportStudentApplications(int studentId, File targetFile) throws IOException {
        List<Application> apps = applicationDAO.findByStudentId(studentId);
        List<String> headers = List.of(
            "Application ID", "Job Title", "Company", "Location", "Match Score (%)", "Status", "Applied Date"
        );

        List<List<String>> rows = new ArrayList<>();
        for (Application a : apps) {
            rows.add(List.of(
                String.valueOf(a.getApplicationId()),
                a.getJobTitle(),
                a.getCompanyName(),
                a.getJobLocation(),
                String.format("%.1f", a.getMatchScore()),
                a.getApplicationStatus().getDisplayName(),
                DateUtil.formatTimestamp(a.getAppliedAt())
            ));
        }

        CsvExporter.exportToCsv(targetFile, headers, rows);
    }

    public void exportRecruiterApplicants(int recruiterId, File targetFile) throws IOException {
        List<Application> apps = applicationDAO.findByRecruiterId(recruiterId);
        List<String> headers = List.of(
            "Application ID", "Candidate Name", "Email", "Phone", "Education",
            "Job Title", "Match Score (%)", "Current Status", "Applied Date", "Recruiter Notes"
        );

        List<List<String>> rows = new ArrayList<>();
        for (Application a : apps) {
            rows.add(List.of(
                String.valueOf(a.getApplicationId()),
                a.getStudentName(),
                a.getStudentEmail(),
                a.getStudentPhone() != null ? a.getStudentPhone() : "",
                a.getStudentEducation() != null ? a.getStudentEducation() : "",
                a.getJobTitle(),
                String.format("%.1f", a.getMatchScore()),
                a.getApplicationStatus().getDisplayName(),
                DateUtil.formatTimestamp(a.getAppliedAt()),
                a.getRecruiterNotes() != null ? a.getRecruiterNotes() : ""
            ));
        }

        CsvExporter.exportToCsv(targetFile, headers, rows);
    }

    public void exportAllJobs(File targetFile) throws IOException {
        List<Job> jobs = jobDAO.findAllJobsAdmin();
        List<String> headers = List.of(
            "Job ID", "Title", "Company", "Location", "Type", "Level", "Openings", "Status", "Created At"
        );

        List<List<String>> rows = new ArrayList<>();
        for (Job j : jobs) {
            rows.add(List.of(
                String.valueOf(j.getJobId()),
                j.getTitle(),
                j.getCompanyName(),
                j.getLocation(),
                j.getEmploymentType(),
                j.getExperienceLevel(),
                String.valueOf(j.getOpenings()),
                j.getJobStatus(),
                DateUtil.formatTimestamp(j.getCreatedAt())
            ));
        }

        CsvExporter.exportToCsv(targetFile, headers, rows);
    }

    public void exportAdminUsers(File targetFile) throws IOException {
        List<User> users = userDAO.findAllUsers();
        List<String> headers = List.of(
            "User ID", "Full Name", "Email", "Role", "Status", "Created At"
        );

        List<List<String>> rows = new ArrayList<>();
        for (User u : users) {
            rows.add(List.of(
                String.valueOf(u.getUserId()),
                u.getFullName(),
                u.getEmail(),
                u.getRole().name(),
                u.getAccountStatus().name(),
                DateUtil.formatTimestamp(u.getCreatedAt())
            ));
        }

        CsvExporter.exportToCsv(targetFile, headers, rows);
    }
}
