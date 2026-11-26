package com.intellihire.service;

import com.intellihire.model.Application;
import com.intellihire.model.ApplicationStatus;
import com.intellihire.model.Job;
import com.intellihire.model.MatchResult;
import com.intellihire.model.StudentProfile;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;
import java.sql.Timestamp;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PdfReportServiceTest {

    @Test
    void testGenerateInterviewApplicationSummaryPdf(@TempDir Path tempDir) throws Exception {
        PdfReportService service = new PdfReportService();

        Application app = new Application();
        app.setApplicationId(101);
        app.setStudentId(10);
        app.setJobId(20);
        app.setStudentName("Harsha Vardhan");
        app.setStudentEmail("harsha@example.com");
        app.setStudentPhone("+1-555-0199");
        app.setStudentEducation("B.S. Computer Science");
        app.setJobTitle("Python Developer");
        app.setCompanyName("IntelliHire");
        app.setJobLocation("San Francisco / Remote");
        app.setMatchScore(100.0);
        app.setApplicationStatus(ApplicationStatus.INTERVIEW);
        app.setInterviewTime(new Timestamp(System.currentTimeMillis() + 86400000L));
        app.setInterviewLocation("Google Meet: https://meet.google.com/int-hire-room");
        app.setRecruiterNotes("Candidate showed exceptional problem-solving skills and clean architecture practices.");

        StudentProfile profile = new StudentProfile();
        profile.setFullName("Harsha Vardhan");
        profile.setEmail("harsha@example.com");
        profile.setPhone("+1-555-0199");
        profile.setEducation("B.S. Computer Science");
        profile.setGraduationYear(2026);

        Job job = new Job();
        job.setTitle("Python Developer");
        job.setCompanyName("IntelliHire");
        job.setLocation("San Francisco / Remote");

        MatchResult match = new MatchResult();
        match.setBasicMatchScore(100.0);
        match.setWeightedMatchScore(100.0);
        match.setMatchedSkills(List.of("Python", "SQL"));
        match.setMissingSkills(List.of());

        File target = tempDir.resolve("interview_summary.pdf").toFile();
        File result = service.generateApplicationSummaryPdf(app, profile, job, match, target);

        assertTrue(result.exists());
        assertTrue(result.length() > 0);

        try (PDDocument doc = PDDocument.load(result)) {
            assertEquals(2, doc.getNumberOfPages());
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(doc).replaceAll("\\s+", " ");
            assertTrue(text.contains("INTELLIHIRE PLATFORM"));
            assertTrue(text.contains("OFFICIAL INTERVIEW INVITATION - CONGRATULATIONS!"));
            assertTrue(text.contains("Candidate showed exceptional problem-solving skills"));
            assertTrue(text.contains("CURATED ACTIONABLE TECHNICAL ROADMAP"));
            assertTrue(text.contains("CANDIDATE PREPARATION CHECKLIST"));
        }
    }

    @Test
    void testGenerateRejectedApplicationSummaryPdf(@TempDir Path tempDir) throws Exception {
        PdfReportService service = new PdfReportService();

        Application app = new Application();
        app.setApplicationId(102);
        app.setStudentId(11);
        app.setJobId(21);
        app.setStudentName("Alex Smith");
        app.setStudentEmail("alex@example.com");
        app.setJobTitle("Backend Java Engineer");
        app.setCompanyName("TechCorp");
        app.setMatchScore(40.0);
        app.setApplicationStatus(ApplicationStatus.REJECTED);
        app.setRecruiterNotes("Core competency in Spring Boot and Docker was missing.");

        StudentProfile profile = new StudentProfile();
        profile.setFullName("Alex Smith");
        profile.setEmail("alex@example.com");

        Job job = new Job();
        job.setTitle("Backend Java Engineer");
        job.setCompanyName("TechCorp");

        MatchResult match = new MatchResult();
        match.setBasicMatchScore(40.0);
        match.setWeightedMatchScore(40.0);
        match.setMatchedSkills(List.of("Java"));
        match.setMissingSkills(List.of("Spring Boot", "Docker"));

        File target = tempDir.resolve("rejected_summary.pdf").toFile();
        File result = service.generateApplicationSummaryPdf(app, profile, job, match, target);

        assertTrue(result.exists());
        assertTrue(result.length() > 0);

        try (PDDocument doc = PDDocument.load(result)) {
            assertEquals(2, doc.getNumberOfPages());
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(doc).replaceAll("\\s+", " ");
            assertTrue(text.contains("APPLICATION OUTCOME & EVALUATION NOTICE"));
            assertTrue(text.contains("you have not met our criteria"));
            assertTrue(text.contains("Spring Boot"));
            assertTrue(text.contains("Docker"));
            assertTrue(text.contains("Core competency in Spring Boot and Docker was missing."));
            assertTrue(text.contains("CURATED ACTIONABLE TECHNICAL ROADMAP"));
            assertFalse(text.contains("SCREENING GUIDELINES"));
        }
    }

    @Test
    void testGenerateSelectedApplicationSummaryPdf(@TempDir Path tempDir) throws Exception {
        PdfReportService service = new PdfReportService();

        Application app = new Application();
        app.setApplicationId(103);
        app.setStudentId(12);
        app.setJobId(22);
        app.setStudentName("Samantha Ray");
        app.setStudentEmail("samantha@example.com");
        app.setJobTitle("Senior Full Stack Lead");
        app.setCompanyName("CloudScale");
        app.setMatchScore(95.0);
        app.setApplicationStatus(ApplicationStatus.SELECTED);
        app.setRecruiterNotes("Top candidate across all interview panels. Offer approved.");

        StudentProfile profile = new StudentProfile();
        profile.setFullName("Samantha Ray");
        profile.setEmail("samantha@example.com");

        Job job = new Job();
        job.setTitle("Senior Full Stack Lead");
        job.setCompanyName("CloudScale");

        MatchResult match = new MatchResult();
        match.setBasicMatchScore(95.0);
        match.setWeightedMatchScore(95.0);
        match.setMatchedSkills(List.of("React", "Node.js", "AWS"));
        match.setMissingSkills(List.of());

        File target = tempDir.resolve("selected_summary.pdf").toFile();
        File result = service.generateApplicationSummaryPdf(app, profile, job, match, target);

        assertTrue(result.exists());
        assertTrue(result.length() > 0);

        try (PDDocument doc = PDDocument.load(result)) {
            assertEquals(2, doc.getNumberOfPages());
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(doc).replaceAll("\\s+", " ");
            assertTrue(text.contains("OFFER OF SELECTION - CONGRATULATIONS!"));
            assertTrue(text.contains("Top candidate across all interview panels"));
            // 6th point (roadmap) removed for selected candidate
            assertFalse(text.contains("CURATED ACTIONABLE TECHNICAL ROADMAP"));
            // Onboarding checklist present
            assertTrue(text.contains("CANDIDATE ONBOARDING CHECKLIST"));
        }
    }
}
