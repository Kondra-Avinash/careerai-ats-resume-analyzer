package com.careerai.atsanalyzer.util;

import com.careerai.atsanalyzer.exception.InvalidFileException;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;
import java.util.regex.Pattern;

/**
 * Validates uploaded files server-side. Client-side validation is a UX nicety
 * only — every rule here is re-checked on the backend because the client can
 * never be trusted.
 */
public final class FileValidationUtil {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "docx");
    private static final long MAX_FILE_SIZE_BYTES = 5L * 1024 * 1024; // 5 MB
    private static final Pattern SAFE_FILENAME = Pattern.compile("[^a-zA-Z0-9._-]");

    private FileValidationUtil() {
    }

    public static void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidFileException("Please upload a resume file.");
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new InvalidFileException("File size must be less than 5 MB.");
        }
        String extension = extractExtension(file.getOriginalFilename());
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new InvalidFileException("Please upload a PDF or DOCX file.");
        }
    }

    public static String extractExtension(String originalFilename) {
        if (originalFilename == null || !originalFilename.contains(".")) {
            return "";
        }
        return originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
    }

    /** Strips any path/control characters so the name is safe to log or display. */
    public static String sanitizeFilename(String originalFilename) {
        if (originalFilename == null) {
            return "resume";
        }
        String nameOnly = originalFilename.replaceAll("^.*[\\\\/]", "");
        String cleaned = SAFE_FILENAME.matcher(nameOnly).replaceAll("_");
        return cleaned.isBlank() ? "resume" : cleaned;
    }
}
