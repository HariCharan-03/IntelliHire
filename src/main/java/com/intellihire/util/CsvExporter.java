package com.intellihire.util;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Robust CSV Exporter adhering to RFC 4180 specifications.
 * Demonstrates Java I/O Streams with BufferedWriter, UTF-8 encoding,
 * and proper escaping of commas, quotation marks, and line breaks.
 */
public class CsvExporter {

    /**
     * Exports a dataset composed of headers and row lists to a specified file.
     *
     * @param targetFile File destination
     * @param headers List of column header names
     * @param rows List of data rows (each row is a list of strings)
     * @throws IOException on I/O error
     */
    public static void exportToCsv(File targetFile, List<String> headers, List<List<String>> rows) throws IOException {
        if (targetFile.getParentFile() != null && !targetFile.getParentFile().exists()) {
            targetFile.getParentFile().mkdirs();
        }

        try (FileOutputStream fos = new FileOutputStream(targetFile);
             OutputStreamWriter osw = new OutputStreamWriter(fos, StandardCharsets.UTF_8);
             BufferedWriter writer = new BufferedWriter(osw)) {

            // Optional UTF-8 Byte Order Mark (BOM) for Excel compatibility
            writer.write('\ufeff');

            // 1. Write Header Row
            writeRow(writer, headers);

            // 2. Write Data Rows
            if (rows != null) {
                for (List<String> row : rows) {
                    writeRow(writer, row);
                }
            }

            writer.flush();
        }
    }

    private static void writeRow(BufferedWriter writer, List<String> cells) throws IOException {
        if (cells == null || cells.isEmpty()) {
            writer.newLine();
            return;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cells.size(); i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append(escapeValue(cells.get(i)));
        }
        writer.write(sb.toString());
        writer.newLine();
    }

    /**
     * Escapes a single CSV field value according to RFC 4180:
     * If the string contains comma, quote, or line break, wrap it in double quotes,
     * and double any inner double quotes.
     */
    public static String escapeValue(String val) {
        if (val == null) {
            return "";
        }
        boolean mustQuote = val.contains(",") || val.contains("\"") || val.contains("\n") || val.contains("\r");
        if (mustQuote) {
            return "\"" + val.replace("\"", "\"\"") + "\"";
        }
        return val;
    }
}
