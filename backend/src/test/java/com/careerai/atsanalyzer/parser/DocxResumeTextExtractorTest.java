package com.careerai.atsanalyzer.parser;

import com.careerai.atsanalyzer.exception.ResumeParsingException;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DocxResumeTextExtractorTest {

    private final DocxResumeTextExtractor extractor = new DocxResumeTextExtractor();

    @Test
    void extractsTextFromAGeneratedDocx() throws Exception {
        byte[] docxBytes = buildSimpleDocx("Alex Morgan - Senior Java Developer");

        String text = extractor.extractText(new ByteArrayInputStream(docxBytes));

        assertThat(text).contains("Alex Morgan");
        assertThat(text).contains("Senior Java Developer");
    }

    @Test
    void throwsFriendlyExceptionForCorruptedFile() {
        InputStream garbage = new ByteArrayInputStream("not a real docx".getBytes());

        assertThatThrownBy(() -> extractor.extractText(garbage))
                .isInstanceOf(ResumeParsingException.class);
    }

    private byte[] buildSimpleDocx(String text) throws Exception {
        try (XWPFDocument document = new XWPFDocument()) {
            XWPFParagraph paragraph = document.createParagraph();
            XWPFRun run = paragraph.createRun();
            run.setText(text);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            document.write(out);
            return out.toByteArray();
        }
    }
}
