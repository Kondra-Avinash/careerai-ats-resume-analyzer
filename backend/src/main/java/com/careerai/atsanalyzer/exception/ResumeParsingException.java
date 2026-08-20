package com.careerai.atsanalyzer.exception;

/** Thrown when resume text cannot be reliably extracted (corrupted/unsupported file). */
public class ResumeParsingException extends RuntimeException {
    public ResumeParsingException(String message) {
        super(message);
    }

    public ResumeParsingException(String message, Throwable cause) {
        super(message, cause);
    }
}
