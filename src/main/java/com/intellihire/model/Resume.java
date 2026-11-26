package com.intellihire.model;

import java.sql.Timestamp;

/**
 * Resume entity representing uploaded document files, storage locations, and extracted text.
 */
public class Resume {
    private int resumeId;
    private int studentId;
    private String originalFilename;
    private String storagePath;
    private String extractedText;
    private Timestamp uploadedAt;
    private String processingStatus; // PENDING, PROCESSED, FAILED

    public Resume() {
        this.processingStatus = "PENDING";
    }

    public Resume(int resumeId, int studentId, String originalFilename, String storagePath,
                  String extractedText, Timestamp uploadedAt, String processingStatus) {
        this.resumeId = resumeId;
        this.studentId = studentId;
        this.originalFilename = originalFilename;
        this.storagePath = storagePath;
        this.extractedText = extractedText;
        this.uploadedAt = uploadedAt;
        this.processingStatus = processingStatus;
    }

    public int getResumeId() {
        return resumeId;
    }

    public void setResumeId(int resumeId) {
        this.resumeId = resumeId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getOriginalFilename() {
        return originalFilename;
    }

    public void setOriginalFilename(String originalFilename) {
        this.originalFilename = originalFilename;
    }

    public String getStoragePath() {
        return storagePath;
    }

    public void setStoragePath(String storagePath) {
        this.storagePath = storagePath;
    }

    public String getExtractedText() {
        return extractedText;
    }

    public void setExtractedText(String extractedText) {
        this.extractedText = extractedText;
    }

    public Timestamp getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(Timestamp uploadedAt) {
        this.uploadedAt = uploadedAt;
    }

    public String getProcessingStatus() {
        return processingStatus;
    }

    public void setProcessingStatus(String processingStatus) {
        this.processingStatus = processingStatus;
    }
}
