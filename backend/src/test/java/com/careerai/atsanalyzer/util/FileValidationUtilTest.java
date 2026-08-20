package com.careerai.atsanalyzer.util;

import com.careerai.atsanalyzer.exception.InvalidFileException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThatCode;

class FileValidationUtilTest {

    @Test
    void rejectsUnsupportedFileType() {
        MockMultipartFile file = new MockMultipartFile("resume", "resume.txt", "text/plain", "hello".getBytes());
        assertThatThrownBy(() -> FileValidationUtil.validate(file))
                .isInstanceOf(InvalidFileException.class)
                .hasMessageContaining("PDF or DOCX");
    }

    @Test
    void rejectsFileOverFiveMegabytes() {
        byte[] tooBig = new byte[6 * 1024 * 1024];
        MockMultipartFile file = new MockMultipartFile("resume", "resume.pdf", "application/pdf", tooBig);
        assertThatThrownBy(() -> FileValidationUtil.validate(file))
                .isInstanceOf(InvalidFileException.class)
                .hasMessageContaining("5 MB");
    }

    @Test
    void rejectsEmptyFile() {
        MockMultipartFile file = new MockMultipartFile("resume", "resume.pdf", "application/pdf", new byte[0]);
        assertThatThrownBy(() -> FileValidationUtil.validate(file))
                .isInstanceOf(InvalidFileException.class);
    }

    @Test
    void acceptsValidPdfAndDocx() {
        MockMultipartFile pdf = new MockMultipartFile("resume", "resume.pdf", "application/pdf", "content".getBytes());
        MockMultipartFile docx = new MockMultipartFile("resume", "resume.docx", "application/vnd.openxmlformats", "content".getBytes());

        assertThatCode(() -> FileValidationUtil.validate(pdf)).doesNotThrowAnyException();
        assertThatCode(() -> FileValidationUtil.validate(docx)).doesNotThrowAnyException();
    }

    @Test
    void sanitizesFilenameToRemoveUnsafeCharacters() {
        String sanitized = FileValidationUtil.sanitizeFilename("../../etc/passwd; rm -rf.pdf");
        assertThatCode(() -> {
            if (sanitized.contains("/") || sanitized.contains(";")) {
                throw new AssertionError("Sanitized filename still contains unsafe characters: " + sanitized);
            }
        }).doesNotThrowAnyException();
    }
}
