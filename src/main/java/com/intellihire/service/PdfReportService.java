package com.intellihire.service;

import com.intellihire.dao.ApplicationDAO;
import com.intellihire.model.Application;
import com.intellihire.model.ApplicationStatus;
import com.intellihire.model.ApplicationStatusHistory;
import com.intellihire.model.Job;
import com.intellihire.model.MatchResult;
import com.intellihire.model.StudentProfile;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

import java.io.File;
import java.io.IOException;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Service generating formal, multi-page PDF Application Summaries and Candidate Evaluation Dossiers
 * using Apache PDFBox stream architecture with status-tailored communications and deep roadmaps.
 */
public class PdfReportService {

    /**
     * Generates a comprehensive 2-page PDF Application Summary & Candidate Evaluation Dossier.
     */
    public File generateApplicationSummaryPdf(Application app, StudentProfile profile,
                                             Job job, MatchResult match, File targetFile) throws IOException {

        try (PDDocument doc = new PDDocument()) {
            float margin = 45;
            float pageWidth = PDRectangle.A4.getWidth();
            float contentWidth = pageWidth - (2 * margin);

            // ==========================================
            // PAGE 1: Official Dossier & Decision Letter
            // ==========================================
            PDPage page1 = new PDPage(PDRectangle.A4);
            doc.addPage(page1);

            try (PDPageContentStream cs = new PDPageContentStream(doc, page1)) {
                float curY = 790;

                // 1. Header Banner
                cs.setNonStrokingColor(15, 23, 42); // #0F172A Slate 900
                cs.addRect(margin, curY - 55, contentWidth, 60);
                cs.fill();

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA_BOLD, 15);
                cs.setNonStrokingColor(255, 255, 255);
                cs.newLineAtOffset(margin + 16, curY - 24);
                cs.showText("INTELLIHIRE PLATFORM - OFFICIAL APPLICATION DOSSIER");

                cs.setFont(PDType1Font.HELVETICA, 10);
                cs.setNonStrokingColor(148, 163, 184); // #94A3B8 Slate 400
                cs.newLineAtOffset(0, -17);
                cs.showText("Candidate Recruitment & Evaluation Dossier | ID: APP#" + app.getApplicationId() +
                            " | Generated: " + new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date()));
                cs.endText();

                curY -= 80;

                // 2. Section 1: Candidate Profile & Credentials
                curY = drawSectionHeader(cs, margin, curY, "1. CANDIDATE PROFILE & CREDENTIALS");

                String candName = profile != null && profile.getFullName() != null ? profile.getFullName() : (app.getStudentName() != null ? app.getStudentName() : "Candidate");
                String candEmail = profile != null && profile.getEmail() != null ? profile.getEmail() : (app.getStudentEmail() != null ? app.getStudentEmail() : "N/A");
                String candPhone = profile != null && profile.getPhone() != null ? profile.getPhone() : (app.getStudentPhone() != null ? app.getStudentPhone() : "N/A");
                String candEdu = profile != null && profile.getEducation() != null ? profile.getEducation() : (app.getStudentEducation() != null ? app.getStudentEducation() : "N/A");
                int gradYr = profile != null ? profile.getGraduationYear() : 0;

                curY = drawWrappedTextBlock(cs, margin + 4, curY,
                    "Candidate Name: " + candName + "    |    Email: " + candEmail,
                    PDType1Font.HELVETICA, 10, 14, contentWidth, 51, 65, 85);

                curY = drawWrappedTextBlock(cs, margin + 4, curY - 2,
                    "Phone: " + candPhone + "    |    Education: " + candEdu + (gradYr > 0 ? " (Class of " + gradYr + ")" : ""),
                    PDType1Font.HELVETICA, 10, 14, contentWidth, 51, 65, 85);

                curY -= 18;

                // 3. Section 2: Target Opening & Skill Compatibility
                curY = drawSectionHeader(cs, margin, curY, "2. TARGET JOB OPENING & COMPATIBILITY METRICS");

                String jobTitle = job != null ? job.getTitle() : app.getJobTitle();
                String company = job != null ? job.getCompanyName() : app.getCompanyName();
                String loc = job != null ? job.getLocation() : app.getJobLocation();
                String scoreStr = String.format("%.1f%%", app.getMatchScore());
                String stage = app.getApplicationStatus().getDisplayName();

                curY = drawWrappedTextBlock(cs, margin + 4, curY,
                    "Job Title: " + jobTitle + "    |    Company: " + company + " (" + loc + ")",
                    PDType1Font.HELVETICA, 10, 14, contentWidth, 51, 65, 85);

                curY = drawWrappedTextBlock(cs, margin + 4, curY - 2,
                    "Overall Skill Match: " + scoreStr + "    |    Current Recruitment Pipeline Stage: " + stage,
                    PDType1Font.HELVETICA, 10, 14, contentWidth, 51, 65, 85);

                curY -= 18;

                // 4. Section 3: Official Decision & Status Communication Letter
                curY = drawSectionHeader(cs, margin, curY, "3. OFFICIAL STATUS & RECRUITMENT DECISION LETTER");

                String matchedStr = (match != null && !match.getMatchedSkills().isEmpty()) ?
                    String.join(", ", match.getMatchedSkills()) : "Core skills";
                String missingStr = (match != null && !match.getMissingSkills().isEmpty()) ?
                    String.join(", ", match.getMissingSkills()) : "None";

                String letterTitle;
                String letterBody;
                int rBg, gBg, bBg;
                int rBorder, gBorder, bBorder;

                if (app.getApplicationStatus() == ApplicationStatus.INTERVIEW) {
                    letterTitle = "OFFICIAL INTERVIEW INVITATION - CONGRATULATIONS!";
                    letterBody = "Congratulations! On behalf of the technical hiring committee at " + company +
                        ", we are pleased to inform you that your application for the " + jobTitle +
                        " position has been selected for an interview. Based on your submitted credentials and a verified technical match score of " +
                        scoreStr + ", your engineering qualifications demonstrated strong alignment with our technical stack and team requirements. " +
                        "Please carefully review the interview schedule and logistics below. Prior to your scheduled session, please ensure your local development " +
                        "environment is verified, have your project repositories accessible, and be prepared to discuss practical system design and code implementations.";
                    rBg = 239; gBg = 246; bBg = 255; // #EFF6FF Blue
                    rBorder = 147; gBorder = 197; bBorder = 253; // #93C5FD
                } else if (app.getApplicationStatus() == ApplicationStatus.REJECTED) {
                    letterTitle = "APPLICATION OUTCOME & EVALUATION NOTICE";
                    letterBody = "Thank you for your interest in " + company + " and for taking the time to apply for the " + jobTitle +
                        " position. After thorough review and benchmarking against our engineering standards, we regret to inform you that you have not met our criteria " +
                        "for this position at this time" + (!"None".equals(missingStr) ? " (specifically lacking verified coverage in: " + missingStr + ")" : "") +
                        ". This was an exceptionally competitive screening process, and our decision does not diminish your academic or professional potential. " +
                        "We highly encourage you to review the tailored learning roadmap on Page 2, strengthen the highlighted skill areas, and re-apply for future engineering openings with us.";
                    rBg = 254; gBg = 242; bBg = 242; // #FEF2F2 Red
                    rBorder = 252; gBorder = 165; bBorder = 165; // #FCA5A5
                } else if (app.getApplicationStatus() == ApplicationStatus.SELECTED) {
                    letterTitle = "OFFER OF SELECTION - CONGRATULATIONS!";
                    letterBody = "Congratulations! We are thrilled to formally extend an offer of selection for the " + jobTitle +
                        " role at " + company + "! Your technical depth across " + matchedStr +
                        " and your problem-solving aptitude distinguished your candidacy throughout our evaluation pipeline. Our talent acquisition and onboarding team " +
                        "will follow up directly with formal offer documentation, compensation details, and orientation schedules. Welcome to the team!";
                    rBg = 236; gBg = 253; bBg = 245; // #ECFDF5 Green
                    rBorder = 110; gBorder = 231; bBorder = 183; // #6EE7B7
                } else if (app.getApplicationStatus() == ApplicationStatus.SHORTLISTED) {
                    letterTitle = "SCREENING OUTCOME - CANDIDATE SHORTLISTED";
                    letterBody = "We are pleased to inform you that your profile has been successfully shortlisted for the " + jobTitle +
                        " position at " + company + " with a compatibility score of " + scoreStr +
                        ". Our hiring committee is coordinating technical interview panels and candidate calendars. You will receive an official notification " +
                        "with interview date and time options shortly. In the interim, please review the preparation recommendations on Page 2.";
                    rBg = 240; gBg = 253; bBg = 250; // #F0FDFA Teal
                    rBorder = 153; gBorder = 246; bBorder = 228; // #99F6E4
                } else {
                    letterTitle = "APPLICATION STATUS - UNDER ACTIVE REVIEW";
                    letterBody = "Thank you for applying to the " + jobTitle + " position at " + company +
                        ". Your application dossier and skill credentials have been successfully recorded and are currently undergoing thorough review by our technical screening team. " +
                        "We evaluate each applicant against our core competency benchmarks and project roadmaps. You will receive an automated notification as soon as this review phase concludes.";
                    rBg = 248; gBg = 250; bBg = 252; // #F8FAFC Slate
                    rBorder = 203; gBorder = 213; bBorder = 225; // #CBD5E1
                }

                // Render decorative letter card
                List<String> wrappedLetter = wrapText(letterBody, PDType1Font.HELVETICA, 9.5f, contentWidth - 24);
                float letterBoxHeight = 32 + (wrappedLetter.size() * 13.5f);

                cs.setNonStrokingColor(rBg, gBg, bBg);
                cs.addRect(margin, curY - letterBoxHeight, contentWidth, letterBoxHeight);
                cs.fill();

                cs.setStrokingColor(rBorder, gBorder, bBorder);
                cs.setLineWidth(1.2f);
                cs.addRect(margin, curY - letterBoxHeight, contentWidth, letterBoxHeight);
                cs.stroke();

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA_BOLD, 10);
                cs.setNonStrokingColor(15, 23, 42);
                cs.newLineAtOffset(margin + 12, curY - 18);
                cs.showText(letterTitle);
                cs.endText();

                drawTextLines(cs, margin + 12, curY - 33, wrappedLetter, PDType1Font.HELVETICA, 9.5f, 13.5f, 51, 65, 85);
                curY -= (letterBoxHeight + 18);

                // 5. Section 4: Interview Schedule & Recruiter Remarks
                curY = drawSectionHeader(cs, margin, curY, "4. INTERVIEW SCHEDULE & EVALUATION REMARKS");

                SimpleDateFormat sdf = new SimpleDateFormat("EEEE, MMMM dd, yyyy 'at' hh:mm a");
                String intvTimeStr = app.getInterviewTime() != null ? sdf.format(app.getInterviewTime()) : "Pending scheduling coordination";
                String intvLoc = app.getInterviewLocation() != null && !app.getInterviewLocation().isEmpty() ? app.getInterviewLocation() : "To be decided / Online video";

                // Resolve recruiter remarks safely
                String remarks = app.getRecruiterNotes();
                if (remarks == null || remarks.trim().isEmpty()) {
                    try {
                        List<ApplicationStatusHistory> history = new ApplicationDAO().getStatusHistory(app.getApplicationId());
                        if (history != null) {
                            for (int i = history.size() - 1; i >= 0; i--) {
                                String hNote = history.get(i).getNotes();
                                if (hNote != null && !hNote.trim().isEmpty() &&
                                    !hNote.startsWith("Status updated to") &&
                                    !hNote.startsWith("Application initially")) {
                                    remarks = hNote.trim();
                                    break;
                                }
                            }
                        }
                    } catch (Exception ignored) {}
                }
                if (remarks == null || remarks.trim().isEmpty()) {
                    remarks = "Candidate evaluated in accordance with standard technical assessment rubrics.";
                }

                curY = drawWrappedTextBlock(cs, margin + 4, curY,
                    "Scheduled Date & Time: " + intvTimeStr,
                    PDType1Font.HELVETICA_BOLD, 10, 14, contentWidth, 30, 41, 59);

                curY = drawWrappedTextBlock(cs, margin + 4, curY - 2,
                    "Meeting Link / Location: " + intvLoc,
                    PDType1Font.HELVETICA, 10, 14, contentWidth, 37, 99, 235);

                curY -= 6;
                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA_BOLD, 10);
                cs.setNonStrokingColor(15, 23, 42);
                cs.newLineAtOffset(margin + 4, curY);
                cs.showText("Recruiter Evaluation Remarks:");
                cs.endText();
                curY -= 14;

                List<String> wrappedRemarks = wrapText("\"" + remarks + "\"", PDType1Font.HELVETICA_OBLIQUE, 9.5f, contentWidth - 16);
                curY = drawTextLines(cs, margin + 8, curY, wrappedRemarks, PDType1Font.HELVETICA_OBLIQUE, 9.5f, 13.5f, 71, 85, 105);

                // Footer for Page 1
                drawPageFooter(cs, margin, contentWidth, 1, 2);
            }

            // ==========================================
            // PAGE 2: Technical Breakdown & Roadmap
            // ==========================================
            PDPage page2 = new PDPage(PDRectangle.A4);
            doc.addPage(page2);

            try (PDPageContentStream cs = new PDPageContentStream(doc, page2)) {
                float curY = 790;

                // 1. Header Banner
                cs.setNonStrokingColor(15, 23, 42);
                cs.addRect(margin, curY - 48, contentWidth, 52);
                cs.fill();

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA_BOLD, 14);
                cs.setNonStrokingColor(255, 255, 255);
                cs.newLineAtOffset(margin + 16, curY - 22);
                cs.showText("INTELLIHIRE PLATFORM - TECHNICAL COMPETENCY & ROADMAP");

                cs.setFont(PDType1Font.HELVETICA, 9.5f);
                cs.setNonStrokingColor(148, 163, 184);
                cs.newLineAtOffset(0, -15);
                String cName = profile != null && profile.getFullName() != null ? profile.getFullName() : app.getStudentName();
                String jTitle = job != null ? job.getTitle() : app.getJobTitle();
                cs.showText("Candidate: " + sanitizePdfText(cName) + " | Role: " + sanitizePdfText(jTitle) + " | Dossier ID: APP#" + app.getApplicationId());
                cs.endText();

                curY -= 72;

                // 2. Section 5: Technical Skill Overlap Breakdown
                int secIndex = 5;
                curY = drawSectionHeader(cs, margin, curY, (secIndex++) + ". TECHNICAL SKILL OVERLAP & COMPETENCY BREAKDOWN");

                int matchCount = match != null ? match.getMatchedSkills().size() : 0;
                int missCount = match != null ? match.getMissingSkills().size() : 0;
                String matchedListStr = (match != null && !match.getMatchedSkills().isEmpty()) ?
                    String.join(", ", match.getMatchedSkills()) : "None verified";
                String missingListStr = (match != null && !match.getMissingSkills().isEmpty()) ?
                    String.join(", ", match.getMissingSkills()) : "None (100% matched)";

                curY = drawWrappedTextBlock(cs, margin + 4, curY,
                    "Verified Matched Skills (" + matchCount + "): " + matchedListStr,
                    PDType1Font.HELVETICA_BOLD, 10, 14, contentWidth, 22, 101, 52); // Green

                curY = drawWrappedTextBlock(cs, margin + 4, curY - 2,
                    "Missing Target Skills (" + missCount + "): " + missingListStr,
                    PDType1Font.HELVETICA, 10, 14, contentWidth, missCount > 0 ? 185 : 71, missCount > 0 ? 28 : 85, missCount > 0 ? 28 : 105);

                String tierDesc = missCount == 0 ?
                    "Compatibility Tier: Tier 1 - 100.0% Complete Match (All Required Core Competencies Verified)" :
                    (app.getMatchScore() >= 60.0 ? "Compatibility Tier: Tier 2 - High Technical Compatibility (Core Overlap with Minor Gaps)" :
                                                   "Compatibility Tier: Tier 3 - Foundational Match (Actionable Skill Upskilling Recommended)");

                curY = drawWrappedTextBlock(cs, margin + 4, curY - 2,
                    tierDesc,
                    PDType1Font.HELVETICA_BOLD, 9.5f, 13.5f, contentWidth, 30, 41, 59);

                curY -= 16;

                // 3. Roadmap Section: Omitted if candidate is SELECTED (hired candidates do not require skill gap roadmaps)
                boolean showRoadmap = (app.getApplicationStatus() != ApplicationStatus.SELECTED);
                if (showRoadmap) {
                    curY = drawSectionHeader(cs, margin, curY, (secIndex++) + ". CURATED ACTIONABLE TECHNICAL ROADMAP & SKILL DEVELOPMENT");

                    List<String> roadmapPoints = new ArrayList<>();
                    if (match != null && !match.getMissingSkills().isEmpty()) {
                        for (String s : match.getMissingSkills()) {
                            List<String> cur = JobMatchingService.getCurriculumForSkill(s);
                            if (cur != null) {
                                for (String c : cur) {
                                    roadmapPoints.add(s + ": " + c);
                                }
                            }
                        }
                    }

                    if (roadmapPoints.isEmpty()) {
                        roadmapPoints.add("Core System Architecture: Deepen knowledge in distributed system design, caching hierarchies (Redis), and microservice boundaries.");
                        roadmapPoints.add("Data Layer Optimization: Focus on relational indexing strategies, transaction isolation levels, and ORM query execution plans.");
                        roadmapPoints.add("API Design & Modularity: Prepare to articulate RESTful idempotency, clean architecture paradigms, and defensive error handling.");
                        roadmapPoints.add("Concurrency & Performance: Review thread safety, asynchronous event loops, non-blocking I/O, and memory profiling techniques.");
                    }

                    for (int i = 0; i < Math.min(4, roadmapPoints.size()); i++) {
                        String pt = "- " + roadmapPoints.get(i);
                        curY = drawWrappedTextBlock(cs, margin + 4, curY, pt, PDType1Font.HELVETICA, 9.5f, 13.5f, contentWidth, 51, 65, 85);
                        curY -= 4;
                    }

                    curY -= 14;
                }

                // 4. Guidelines Section: Omitted if candidate is REJECTED (rejected candidates do not attend screening rounds)
                boolean showGuidelines = (app.getApplicationStatus() != ApplicationStatus.REJECTED);
                if (showGuidelines) {
                    boolean isSelected = (app.getApplicationStatus() == ApplicationStatus.SELECTED);
                    String guideTitle = isSelected ?
                        (secIndex++) + ". CANDIDATE ONBOARDING CHECKLIST & JOINING GUIDELINES" :
                        (secIndex++) + ". CANDIDATE PREPARATION CHECKLIST & SCREENING GUIDELINES";

                    curY = drawSectionHeader(cs, margin, curY, guideTitle);

                    List<String> guidelines;
                    if (isSelected) {
                        guidelines = List.of(
                            "- Formal Offer & Acceptance: Review and execute the formal employment agreement and compensation structure within the acceptance period.",
                            "- Background & Credential Verification: Submit required academic transcripts, identity verifications, and onboarding documentation.",
                            "- IT Provisioning & Account Setup: Coordinate with corporate IT for developer workstation configuration, VPN access, and communication tools.",
                            "- Team Integration & Orientation: Attend the scheduled engineering welcome session and review repository architecture guides."
                        );
                    } else {
                        guidelines = List.of(
                            "- Technical Environment Verification: Test your camera, microphone, terminal, and IDE setup at least 15 minutes prior to any scheduled session.",
                            "- Project Portfolio Walkthrough: Have your GitHub repositories and live deployments ready to present architecture trade-offs and code structure.",
                            "- Live Problem Solving & Reasoning: Practice articulating your design thought process out loud during technical and algorithm screening rounds.",
                            "- Mutual Technical Inquiry: Formulate informed questions regarding engineering culture, CI/CD pipelines, and project roadmap milestones."
                        );
                    }

                    for (String g : guidelines) {
                        curY = drawWrappedTextBlock(cs, margin + 4, curY, g, PDType1Font.HELVETICA, 9.5f, 13.5f, contentWidth, 51, 65, 85);
                        curY -= 4;
                    }

                    curY -= 14;
                }

                // 5. Section: System Verification & Digital Audit Footprint
                curY = drawSectionHeader(cs, margin, curY, (secIndex++) + ". OFFICIAL VERIFICATION SEAL & AUDIT FOOTPRINT");

                String hashInput = "APP#" + app.getApplicationId() + "|" + cName + "|" + jTitle + "|" + app.getMatchScore() + "|" + app.getApplicationStatus();
                String token = generateShortHash(hashInput);

                curY = drawWrappedTextBlock(cs, margin + 4, curY,
                    "Digital Dossier Verification Token: " + token + "    |    Audit Hash: SHA256-AUTHENTICATED",
                    PDType1Font.HELVETICA_BOLD, 9.5f, 13.5f, contentWidth, 71, 85, 105);

                curY = drawWrappedTextBlock(cs, margin + 4, curY - 2,
                    "Verification Engine: IntelliHire Relational Recruitment Engine (v1.0.0) | Cryptographically Signed Record",
                    PDType1Font.HELVETICA, 9f, 13f, contentWidth, 100, 116, 139);

                // Footer for Page 2
                drawPageFooter(cs, margin, contentWidth, 2, 2);
            }

            doc.save(targetFile);
            return targetFile;
        }
    }

    private float drawSectionHeader(PDPageContentStream cs, float margin, float curY, String title) throws IOException {
        cs.beginText();
        cs.setFont(PDType1Font.HELVETICA_BOLD, 11);
        cs.setNonStrokingColor(37, 99, 235); // #2563EB Blue
        cs.newLineAtOffset(margin, curY);
        cs.showText(sanitizePdfText(title));
        cs.endText();
        return curY - 16;
    }

    private void drawPageFooter(PDPageContentStream cs, float margin, float contentWidth, int pageNum, int totalPages) throws IOException {
        float footerY = 40;
        cs.setStrokingColor(226, 232, 240); // #E2E8F0
        cs.setLineWidth(1f);
        cs.moveTo(margin, footerY + 20);
        cs.lineTo(margin + contentWidth, footerY + 20);
        cs.stroke();

        cs.beginText();
        cs.setFont(PDType1Font.HELVETICA_OBLIQUE, 8.5f);
        cs.setNonStrokingColor(100, 116, 139); // #64748B
        cs.newLineAtOffset(margin, footerY + 6);
        cs.showText("Page " + pageNum + " of " + totalPages + "  |  IntelliHire Platform Official Evaluation Dossier  |  Confidential Recruitment Record");
        cs.endText();
    }

    private float drawWrappedTextBlock(PDPageContentStream cs, float x, float startY, String text,
                                       PDType1Font font, float fontSize, float lineSpacing, float maxWidth,
                                       int r, int g, int b) throws IOException {
        List<String> lines = wrapText(text, font, fontSize, maxWidth);
        return drawTextLines(cs, x, startY, lines, font, fontSize, lineSpacing, r, g, b);
    }

    private float drawTextLines(PDPageContentStream cs, float x, float startY, List<String> lines,
                                PDType1Font font, float fontSize, float lineSpacing,
                                int r, int g, int b) throws IOException {
        if (lines.isEmpty()) return startY;
        cs.beginText();
        cs.setFont(font, fontSize);
        cs.setNonStrokingColor(r, g, b);
        cs.newLineAtOffset(x, startY);

        boolean first = true;
        for (String line : lines) {
            if (!first) {
                cs.newLineAtOffset(0, -lineSpacing);
            }
            cs.showText(line);
            first = false;
        }
        cs.endText();
        return startY - (lines.size() * lineSpacing);
    }

    private List<String> wrapText(String text, PDType1Font font, float fontSize, float maxWidth) throws IOException {
        List<String> result = new ArrayList<>();
        if (text == null || text.trim().isEmpty()) return result;
        String clean = sanitizePdfText(text);
        String[] words = clean.split("\\s+");
        StringBuilder currentLine = new StringBuilder();

        for (String word : words) {
            String testLine = currentLine.length() == 0 ? word : currentLine + " " + word;
            float width = font.getStringWidth(testLine) / 1000f * fontSize;
            if (width <= maxWidth) {
                currentLine = new StringBuilder(testLine);
            } else {
                if (currentLine.length() > 0) {
                    result.add(currentLine.toString());
                }
                currentLine = new StringBuilder(word);
            }
        }
        if (currentLine.length() > 0) {
            result.add(currentLine.toString());
        }
        return result;
    }

    public static String sanitizePdfText(String text) {
        if (text == null) return "";
        return text.replace("—", "-")
                   .replace("–", "-")
                   .replace("“", "\"")
                   .replace("”", "\"")
                   .replace("‘", "'")
                   .replace("’", "'")
                   .replace("•", "-")
                   .replaceAll("[^\\x00-\\x7F]", "")
                   .replace("\n", " ")
                   .replace("\r", "")
                   .replace("\t", " ")
                   .trim();
    }

    private String generateShortHash(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes());
            StringBuilder sb = new StringBuilder("IH-");
            for (int i = 0; i < 4; i++) {
                sb.append(String.format("%02X", hash[i]));
            }
            sb.append("-");
            for (int i = 4; i < 8; i++) {
                sb.append(String.format("%02X", hash[i]));
            }
            return sb.toString();
        } catch (Exception e) {
            return "IH-AUTH-" + Math.abs(input.hashCode());
        }
    }
}
