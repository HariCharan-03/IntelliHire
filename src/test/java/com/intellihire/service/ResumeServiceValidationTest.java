package com.intellihire.service;

import com.intellihire.exception.ResumeProcessingException;
import com.intellihire.model.Skill;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ResumeServiceValidationTest {

    @Test
    void testValidResumeDetection() {
        ResumeService service = new ResumeService();

        String validResumeText = "INJAM VENKATA GOPI HARSHA VARDHAN\n" +
            "Email: harshainjam1@gmail.com | Phone: +91-9550025657\n" +
            "EDUCATION: SKM University, Cumulative GPA: 9.33, B.Tech Computer Science\n" +
            "PROJECTS: SoulSync AI Platform, AgriVision\n" +
            "SKILLS: Python, C++, HTML, CSS, JavaScript, Git, SQL, MongoDB";

        Skill s1 = new Skill("Python");
        Skill s2 = new Skill("C++");
        Set<Skill> skills = Set.of(s1, s2);

        assertTrue(service.isValidResumeContent(validResumeText, skills));
    }

    @Test
    void testIrrelevantDocumentRejection() {
        ResumeService service = new ResumeService();

        // 1. Irrelevant receipt
        String receiptText = "WALMART SUPERCENTER\n" +
            "Manager: John Doe\n" +
            "Milk: $3.99\nBread: $2.49\nEggs: $4.50\n" +
            "Total: $10.98\nTax: $0.88\nTHANK YOU FOR SHOPPING!";
        assertFalse(service.isValidResumeContent(receiptText, Collections.emptySet()));

        // 2. Random lyrics / poem / notes
        String notesText = "Meeting notes from yesterday: We need to discuss Q3 marketing strategies and coffee machine maintenance.";
        assertFalse(service.isValidResumeContent(notesText, Collections.emptySet()));

        // 3. Short gibberish
        String shortText = "Hello world";
        assertFalse(service.isValidResumeContent(shortText, Collections.emptySet()));

        // 4. Null text
        assertFalse(service.isValidResumeContent(null, Collections.emptySet()));
    }
}
