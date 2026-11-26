package com.intellihire.util;

import com.intellihire.config.DatabaseConfig;
import com.intellihire.exception.ResumeProcessingException;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * File I/O utility demonstrating stream operations, file copying,
 * and security defenses against path traversal.
 */
public class FileUtil {
    private static final long MAX_FILE_SIZE_BYTES = 10 * 1024 * 1024; // 10MB

    /**
     * Ensures application storage directory exists.
     */
    public static Path getStorageDirectory() throws IOException {
        String dirName = DatabaseConfig.getResumeStorageDir();
        Path dirPath = Paths.get(dirName).toAbsolutePath().normalize();
        if (!Files.exists(dirPath)) {
            Files.createDirectories(dirPath);
        }
        return dirPath;
    }

    /**
     * Validates and copies an uploaded PDF file into the controlled application directory.
     * Uses Java I/O Streams with try-with-resources.
     *
     * @param sourceFile Selected user file
     * @return Path to the stored copy
     */
    public static Path copyResumeToStorage(File sourceFile) throws ResumeProcessingException {
        if (sourceFile == null || !sourceFile.exists() || !sourceFile.isFile()) {
            throw new ResumeProcessingException("Source file does not exist or is invalid.");
        }

        // Validate extension
        String name = sourceFile.getName().toLowerCase();
        if (!name.endsWith(".pdf") && !name.endsWith(".png") && !name.endsWith(".jpg") && !name.endsWith(".jpeg") && !name.endsWith(".webp")) {
            throw new ResumeProcessingException("Unsupported file type. Supported formats: PDF, PNG, JPG, JPEG.");
        }

        // Validate file size
        if (sourceFile.length() > MAX_FILE_SIZE_BYTES) {
            throw new ResumeProcessingException("File size exceeds 10MB limit. Current size: " + (sourceFile.length() / (1024 * 1024)) + "MB");
        }

        if (sourceFile.length() == 0) {
            throw new ResumeProcessingException("Uploaded resume file is empty (0 bytes).");
        }

        try {
            Path targetDir = getStorageDirectory();
            String ext = ".pdf";
            int dotIdx = sourceFile.getName().lastIndexOf('.');
            if (dotIdx > 0) {
                ext = sourceFile.getName().substring(dotIdx).toLowerCase();
            }
            String safeUniqueFilename = "resume_" + UUID.randomUUID().toString() + ext;
            Path targetPath = targetDir.resolve(safeUniqueFilename).normalize();

            // Guard against path traversal
            if (!targetPath.startsWith(targetDir)) {
                throw new ResumeProcessingException("Security violation: Path traversal detected.");
            }

            // Copy using FileStreams with buffer
            try (FileInputStream inStream = new FileInputStream(sourceFile);
                 FileOutputStream outStream = new FileOutputStream(targetPath.toFile())) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = inStream.read(buffer)) != -1) {
                    outStream.write(buffer, 0, bytesRead);
                }
                outStream.flush();
            }

            return targetPath;
        } catch (IOException e) {
            throw new ResumeProcessingException("Failed to store uploaded file: " + e.getMessage(), e);
        }
    }
}
