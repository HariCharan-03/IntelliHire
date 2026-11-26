package com.intellihire.service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Optional AI Enhancement Service providing LLM-powered resume insights.
 * Operates strictly with user consent.
 * Falls back transparently to deterministic offline suggestions when API key is missing or offline.
 */
public class AIService {

    public static boolean isAiConfigured() {
        String key = System.getenv("AI_API_KEY");
        return key != null && !key.trim().isEmpty();
    }

    /**
     * Generates resume improvement advice or career recommendations.
     *
     * @param resumeText Plain text of candidate resume
     * @param targetJobTitle Optional target role
     * @return AI-generated recommendations or deterministic offline fallback
     */
    public String getResumeSuggestions(String resumeText, String targetJobTitle) {
        if (!isAiConfigured()) {
            return getOfflineFallbackAdvice(targetJobTitle);
        }

        try {
            String apiKey = System.getenv("AI_API_KEY").trim();
            String endpoint = System.getenv("AI_API_ENDPOINT");
            if (endpoint == null || endpoint.trim().isEmpty()) {
                endpoint = "https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent?key=" + apiKey;
            } else if (!endpoint.contains("key=")) {
                endpoint = endpoint + (endpoint.contains("?") ? "&" : "?") + "key=" + apiKey;
            }

            URL url = new URL(endpoint);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(12000);
            conn.setDoOutput(true);

            String prompt = "Review this resume for a " + (targetJobTitle != null ? targetJobTitle : "software engineering") +
                            " role. Provide 3 specific resume bullet point improvement suggestions and 2 key technical focus areas:\n\n" +
                            (resumeText.length() > 2000 ? resumeText.substring(0, 2000) : resumeText);

            // Escape json prompt
            String escaped = prompt.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
            String requestBody = "{\"contents\":[{\"parts\":[{\"text\":\"" + escaped + "\"}]}]}";

            try (OutputStream os = conn.getOutputStream()) {
                os.write(requestBody.getBytes(StandardCharsets.UTF_8));
                os.flush();
            }

            int code = conn.getResponseCode();
            if (code == 200) {
                StringBuilder response = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                }
                return parseGeminiResponse(response.toString());
            } else {
                return getOfflineFallbackAdvice(targetJobTitle);
            }
        } catch (Exception e) {
            System.err.println("[AIService] External API call failed, using built-in deterministic fallback: " + e.getMessage());
            return getOfflineFallbackAdvice(targetJobTitle);
        }
    }

    private String parseGeminiResponse(String json) {
        try {
            int textIdx = json.indexOf("\"text\": \"");
            if (textIdx != -1) {
                int start = textIdx + 9;
                int end = json.indexOf("\"", start);
                if (end != -1) {
                    return json.substring(start, end)
                            .replace("\\n", "\n")
                            .replace("\\\"", "\"");
                }
            }
        } catch (Exception ignored) {}
        return json;
    }

    private String getOfflineFallbackAdvice(String targetJobTitle) {
        String role = targetJobTitle != null ? targetJobTitle : "Software Engineering";
        return "=== IntelliHire Deterministic Career Recommendations (" + role + ") ===\n\n" +
               "1. Quantify Impact: Use the Google XYZ formula: 'Accomplished [X] as measured by [Y], by doing [Z]'.\n" +
               "2. Align Keywords: Ensure core technologies (e.g. Java, SQL, Git, REST APIs) appear directly in project bullet points.\n" +
               "3. GitHub & Portfolio: Include direct hyperlinks to active GitHub repositories with complete README documentation.\n" +
               "4. Technical Breadth: Highlight full stack and backend architecture experience such as database indexing and microservices.\n" +
               "\n(Note: External AI API key not configured; displaying verified deterministic offline recommendations.)";
    }
}
