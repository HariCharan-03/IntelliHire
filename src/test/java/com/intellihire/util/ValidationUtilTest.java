package com.intellihire.util;

import com.intellihire.exception.ValidationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ValidationUtilTest {

    @Test
    @DisplayName("Valid email formats should pass validation")
    public void testValidEmails() {
        assertDoesNotThrow(() -> ValidationUtil.validateEmail("student@university.edu"));
        assertDoesNotThrow(() -> ValidationUtil.validateEmail("john.doe+work@company.co.in"));
        assertDoesNotThrow(() -> ValidationUtil.validateEmail("recruiter@techcorp.com"));
    }

    @Test
    @DisplayName("Invalid email formats should throw ValidationException")
    public void testInvalidEmails() {
        assertThrows(ValidationException.class, () -> ValidationUtil.validateEmail("not-an-email"));
        assertThrows(ValidationException.class, () -> ValidationUtil.validateEmail("missing@domain"));
        assertThrows(ValidationException.class, () -> ValidationUtil.validateEmail(""));
        assertThrows(ValidationException.class, () -> ValidationUtil.validateEmail(null));
    }

    @Test
    @DisplayName("Passwords under 6 characters should be rejected")
    public void testPasswordLength() {
        assertThrows(ValidationException.class, () -> ValidationUtil.validatePassword("12345"));
        assertDoesNotThrow(() -> ValidationUtil.validatePassword("123456"));
    }

    @Test
    @DisplayName("Graduation years outside valid range should throw ValidationException")
    public void testGraduationYear() {
        assertThrows(ValidationException.class, () -> ValidationUtil.validateGraduationYear(1950));
        assertThrows(ValidationException.class, () -> ValidationUtil.validateGraduationYear(2050));
        assertDoesNotThrow(() -> ValidationUtil.validateGraduationYear(2026));
    }
}
