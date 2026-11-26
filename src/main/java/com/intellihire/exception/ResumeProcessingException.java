package com.intellihire.exception;

public class ResumeProcessingException extends Exception {
    public ResumeProcessingException(String message) {
        super(message);
    }

    public ResumeProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}
