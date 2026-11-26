package com.intellihire.util;

import com.intellihire.exception.ValidationException;

import java.util.regex.Pattern;

/**
 * Validation utility for user input, form fields, and file upload parameters.
 */
public class ValidationUtil {
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");

    public static void validateNotEmpty(String value, String fieldName) throws ValidationException {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " is required and cannot be empty.");
        }
    }

    public static void validateEmail(String email) throws ValidationException {
        validateNotEmpty(email, "Email");
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new ValidationException("Invalid email format: " + email);
        }
    }

    public static void validatePassword(String password) throws ValidationException {
        validateNotEmpty(password, "Password");
        if (password.length() < 6) {
            throw new ValidationException("Password must be at least 6 characters long.");
        }
    }

    public static void validateGraduationYear(int year) throws ValidationException {
        if (year < 1970 || year > 2035) {
            throw new ValidationException("Please enter a valid graduation year between 1970 and 2035.");
        }
    }

    public static void validatePositiveNumber(int num, String fieldName) throws ValidationException {
        if (num <= 0) {
            throw new ValidationException(fieldName + " must be greater than zero.");
        }
    }
}
