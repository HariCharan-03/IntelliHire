package com.intellihire.service;

import com.intellihire.dao.ResumeDAO;
import com.intellihire.dao.SkillDAO;
import com.intellihire.exception.ResumeProcessingException;
import com.intellihire.model.Resume;
import com.intellihire.model.Skill;
import com.intellihire.model.StudentSkill;
import com.intellihire.util.FileUtil;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Service for PDF resume parsing, text extraction via Apache PDFBox,
 * and automated skill detection with database persistence.
 */
public class ResumeService {
    private final ResumeDAO resumeDAO;
    private final SkillDAO skillDAO;
    private final SkillExtractionService skillExtractionService;

    // Standard structural resume indicators used to validate legitimate resume documents
    private static final Set<String> RESUME_INDICATORS = Set.of(
        "education", "experience", "skills", "projects", "qualification", "qualifications",
        "curriculum vitae", "resume", "work experience", "employment", "certifications",
        "certification", "academic", "university", "college", "bachelor", "master",
        "degree", "b.tech", "b.e", "b.s", "m.s", "m.tech", "gpa", "cgpa", "contact",
        "email", "phone", "linkedin", "github", "summary", "profile", "objective",
        "coursework", "internship", "intern", "extracurricular", "achievements", "technologies"
    );

    public ResumeService() {
        this.resumeDAO = new ResumeDAO();
        this.skillDAO = new SkillDAO();
        this.skillExtractionService = new SkillExtractionService(this.skillDAO);
    }

    public ResumeService(ResumeDAO resumeDAO, SkillDAO skillDAO, SkillExtractionService skillExtractionService) {
        this.resumeDAO = resumeDAO;
        this.skillDAO = skillDAO;
        this.skillExtractionService = skillExtractionService;
    }

    /**
     * Extracts plain text from a text-based PDF using Apache PDFBox.
     * Detects scanned/image-only PDFs and empty files gracefully.
     *
     * @param pdfFile Target PDF file
     * @return Extracted plain text
     * @throws ResumeProcessingException if corrupted, encrypted, or image-only
     */
    public String extractTextFromPdf(File pdfFile) throws ResumeProcessingException {
        if (pdfFile == null || !pdfFile.exists()) {
            throw new ResumeProcessingException("PDF file not found.");
        }

        try (PDDocument document = PDDocument.load(pdfFile)) {
            if (document.isEncrypted()) {
                throw new ResumeProcessingException("The selected PDF is password-protected or encrypted.");
            }

            if (document.getNumberOfPages() == 0) {
                throw new ResumeProcessingException("PDF document has 0 pages.");
            }

            PDFTextStripper textStripper = new PDFTextStripper();
            textStripper.setSortByPosition(true);
            String text = textStripper.getText(document);

            // If text is extracted cleanly, return it
            if (text != null && text.trim().length() >= 20) {
                return text.trim();
            }

            // Fallback: Document appears scanned / image-only; perform Optical Character Recognition (OCR)
            try {
                PDFRenderer renderer = new PDFRenderer(document);
                StringBuilder ocrPdfText = new StringBuilder();
                int maxPages = Math.min(document.getNumberOfPages(), 3); // OCR up to first 3 pages
                for (int p = 0; p < maxPages; p++) {
                    BufferedImage bim = renderer.renderImageWithDPI(p, 180);
                    File tempImg = File.createTempFile("pdf_page_ocr_", ".png");
                    try {
                        ImageIO.write(bim, "PNG", tempImg);
                        String pageText = extractTextFromImage(tempImg);
                        if (pageText != null && !pageText.trim().isEmpty()) {
                            ocrPdfText.append(pageText).append("\n");
                        }
                    } finally {
                        tempImg.delete();
                    }
                }
                if (ocrPdfText.length() > 0) {
                    return ocrPdfText.toString().trim();
                }
            } catch (Exception ocrEx) {
                System.err.println("[ResumeService] Scanned PDF OCR fallback failed: " + ocrEx.getMessage());
            }

            if (text != null && !text.trim().isEmpty()) {
                return text.trim();
            }

            throw new ResumeProcessingException(
                "No extractable text recognized in this PDF. It appears to be an empty or low-resolution scanned document."
            );
        } catch (IOException e) {
            // Intelligent fallback: if the file was mislabeled as PDF or has trailer corruption, try OCR
            try {
                String ocrResult = extractTextFromImage(pdfFile);
                if (ocrResult != null && !ocrResult.trim().isEmpty()) {
                    return ocrResult.trim();
                }
            } catch (Exception ignored) {}
            throw new ResumeProcessingException("Failed to read PDF document. The file may be corrupted: " + e.getMessage(), e);
        }
    }

    /**
     * Extracts text from an image resume (PNG, JPG, JPEG) using native macOS Vision OCR.
     */
    public String extractTextFromImage(File imageFile) throws ResumeProcessingException {
        if (imageFile == null || !imageFile.exists()) {
            throw new ResumeProcessingException("Image file not found.");
        }

        File ocrBinary = new File("scripts/ocr_extractor");
        if (!ocrBinary.exists()) {
            throw new ResumeProcessingException("OCR engine binary not found at scripts/ocr_extractor.");
        }

        try {
            ProcessBuilder pb = new ProcessBuilder(ocrBinary.getAbsolutePath(), imageFile.getAbsolutePath());
            pb.redirectErrorStream(true);
            Process process = pb.start();

            StringBuilder text = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    text.append(line).append("\n");
                }
            }

            boolean finished = process.waitFor(15, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                throw new ResumeProcessingException("OCR extraction timed out.");
            }

            if (process.exitValue() != 0) {
                throw new ResumeProcessingException("OCR extraction exited with code " + process.exitValue());
            }

            String result = text.toString().trim();
            if (result.isEmpty()) {
                throw new ResumeProcessingException("No legible text recognized in the uploaded image. Please ensure the resume image is clear.");
            }
            return result;
        } catch (Exception e) {
            if (e instanceof ResumeProcessingException) throw (ResumeProcessingException) e;
            throw new ResumeProcessingException("Failed to extract text from image: " + e.getMessage(), e);
        }
    }

    /**
     * Extracts text from either PDF or supported image files (PNG, JPG, JPEG, WEBP).
     */
    public String extractText(File file) throws ResumeProcessingException {
        if (file == null || !file.exists()) {
            throw new ResumeProcessingException("Resume file not found.");
        }
        String name = file.getName().toLowerCase();
        if (name.endsWith(".png") || name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".webp")) {
            return extractTextFromImage(file);
        } else if (name.endsWith(".pdf")) {
            return extractTextFromPdf(file);
        } else {
            // Intelligent fallback: try image OCR
            try {
                return extractTextFromImage(file);
            } catch (Exception ex) {
                throw new ResumeProcessingException("Unsupported resume format. Supported formats: PDF, PNG, JPG, JPEG.");
            }
        }
    }

    /**
     * Uploads, extracts text from, and parses skills for a student's resume (PDF or Image).
     *
     * @param studentId Candidate student ID
     * @param sourceFile Original user-selected PDF or Image file
     * @param autoSaveSkills If true, saves identified skills to student_skills
     * @return List of identified Skill objects
     */
    public List<Skill> processResumeUpload(int studentId, File sourceFile, boolean autoSaveSkills) throws ResumeProcessingException {
        // 1. Copy file to safe controlled storage
        Path storedPath = FileUtil.copyResumeToStorage(sourceFile);

        // 2. Extract text using PDFBox or native OCR
        String extractedText;
        try {
            extractedText = extractText(storedPath.toFile());
        } catch (ResumeProcessingException e) {
            try { storedPath.toFile().delete(); } catch (Exception ignored) {}
            throw e;
        }

        // 3. Extract Skills from text
        Set<Skill> detectedSkills = skillExtractionService.extractSkills(extractedText);

        // 4. Validate whether the uploaded document is a valid resume
        if (!isValidResumeContent(extractedText, detectedSkills)) {
            // Delete stored file so it does not persist on disk
            try { storedPath.toFile().delete(); } catch (Exception ignored) {}
            throw new ResumeProcessingException(
                "Please upload a valid resume. The uploaded document does not contain recognizable resume sections (such as education, experience, or technical skills)."
            );
        }

        // 5. Save Resume metadata in MySQL (only if validated)
        Resume resume = new Resume();
        resume.setStudentId(studentId);
        resume.setOriginalFilename(sourceFile.getName());
        resume.setStoragePath(storedPath.toAbsolutePath().toString());
        resume.setExtractedText(extractedText);
        resume.setProcessingStatus("PROCESSED");

        resumeDAO.createResume(resume);

        List<Skill> skillList = new ArrayList<>(detectedSkills);

        // 6. Persist extracted skills if requested
        if (autoSaveSkills) {
            for (Skill skill : skillList) {
                StudentSkill ss = new StudentSkill(studentId, skill.getSkillId(), "EXTRACTED", 0.90);
                skillDAO.saveStudentSkill(ss);
            }
        }

        return skillList;
    }

    /**
     * Validates whether extracted document text exhibits legitimate resume characteristics.
     * Rejects arbitrary photos, receipts, landscapes, or irrelevant text files.
     */
    public boolean isValidResumeContent(String text, Set<Skill> detectedSkills) {
        if (text == null || text.trim().length() < 40) {
            return false;
        }

        String lower = text.toLowerCase();
        int indicatorMatches = 0;
        for (String indicator : RESUME_INDICATORS) {
            if (lower.contains(indicator)) {
                indicatorMatches++;
            }
        }

        int skillCount = detectedSkills != null ? detectedSkills.size() : 0;

        // If candidate has detected technical skills and at least 1 structural resume indicator
        if (skillCount >= 1 && indicatorMatches >= 1) {
            return true;
        }

        // If document has multiple structural resume sections (e.g. Education, Projects, Experience)
        if (indicatorMatches >= 2 && text.trim().length() >= 80) {
            return true;
        }

        // If strong technical skills detected (e.g. 2+ skills)
        if (skillCount >= 2) {
            return true;
        }

        return false;
    }

    public Resume getLatestResume(int studentId) {
        return resumeDAO.findLatestByStudentId(studentId);
    }
}
