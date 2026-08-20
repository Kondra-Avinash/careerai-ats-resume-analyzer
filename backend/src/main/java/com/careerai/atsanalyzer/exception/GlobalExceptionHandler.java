package com.careerai.atsanalyzer.exception;

import com.careerai.atsanalyzer.dto.ErrorResponseDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/**
 * Centralised error handling. Nothing here ever leaks a stack trace, an
 * internal file path, or a raw exception message to the client — every
 * response is a friendly, user-facing string plus a stable error code.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(InvalidFileException.class)
    public ResponseEntity<ErrorResponseDto> handleInvalidFile(InvalidFileException ex) {
        return ResponseEntity.badRequest().body(ErrorResponseDto.of("INVALID_FILE", ex.getMessage()));
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ErrorResponseDto> handleInvalidRequest(InvalidRequestException ex) {
        return ResponseEntity.badRequest().body(ErrorResponseDto.of("INVALID_REQUEST", ex.getMessage()));
    }

    @ExceptionHandler(ResumeParsingException.class)
    public ResponseEntity<ErrorResponseDto> handleParsing(ResumeParsingException ex) {
        log.warn("Resume parsing failed: {}", ex.getMessage());
        return ResponseEntity.unprocessableEntity().body(ErrorResponseDto.of(
                "RESUME_PARSE_FAILED",
                "We could not read this resume. Please try uploading another PDF or DOCX file."));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponseDto> handleTooLarge(MaxUploadSizeExceededException ex) {
        return ResponseEntity.badRequest().body(ErrorResponseDto.of(
                "FILE_TOO_LARGE", "File size must be less than 5 MB."));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDto> handleValidation(MethodArgumentNotValidException ex) {
        return ResponseEntity.badRequest().body(ErrorResponseDto.of(
                "VALIDATION_FAILED", "Please check your input and try again."));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleUnexpected(Exception ex) {
        log.error("Unexpected server error", ex);
        return ResponseEntity.internalServerError().body(ErrorResponseDto.of(
                "INTERNAL_ERROR",
                "Something went wrong on our end. Please try again in a moment."));
    }
}
