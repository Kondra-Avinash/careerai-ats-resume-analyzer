package com.careerai.atsanalyzer.exception;

/** Thrown for validation failures on request fields (e.g. job description too short). */
public class InvalidRequestException extends RuntimeException {
    public InvalidRequestException(String message) {
        super(message);
    }
}
