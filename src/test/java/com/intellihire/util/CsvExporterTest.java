package com.intellihire.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CsvExporterTest {

    @Test
    @DisplayName("Should correctly escape quotes, commas, and line breaks according to RFC 4180")
    public void testEscapeValue() {
        assertEquals("SimpleText", CsvExporter.escapeValue("SimpleText"));
        assertEquals("\"Hello, World\"", CsvExporter.escapeValue("Hello, World"));
        assertEquals("\"Line 1\nLine 2\"", CsvExporter.escapeValue("Line 1\nLine 2"));
        assertEquals("\"He said \"\"Yes\"\"\"", CsvExporter.escapeValue("He said \"Yes\""));
    }

    @Test
    @DisplayName("Should export CSV file with proper UTF-8 content and formatting")
    public void testExportToCsv(@TempDir Path tempDir) throws IOException {
        File csvFile = tempDir.resolve("test_export.csv").toFile();

        List<String> headers = List.of("Name", "Role", "Notes");
        List<List<String>> rows = List.of(
            List.of("Alex Mercer", "STUDENT", "Java, SQL & Spring Boot experience"),
            List.of("Sarah Jenkins", "RECRUITER", "Hiring for \"Senior Engineer\", Remote")
        );

        CsvExporter.exportToCsv(csvFile, headers, rows);

        assertTrue(csvFile.exists());
        List<String> lines = Files.readAllLines(csvFile.toPath());
        assertTrue(lines.size() >= 3);
        // Header
        assertTrue(lines.get(0).contains("Name,Role,Notes"));
        // First row with comma in notes
        assertTrue(lines.get(1).contains("\"Java, SQL & Spring Boot experience\""));
        // Second row with quotes and commas
        assertTrue(lines.get(2).contains("\"Hiring for \"\"Senior Engineer\"\", Remote\""));
    }
}
