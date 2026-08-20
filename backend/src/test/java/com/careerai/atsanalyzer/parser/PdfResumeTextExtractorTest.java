package com.careerai.atsanalyzer.parser;

import com.careerai.atsanalyzer.exception.ResumeParsingException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PdfResumeTextExtractorTest {

    private final PdfResumeTextExtractor extractor = new PdfResumeTextExtractor();

    @Test
    void extractsTextFromAGeneratedPdf() throws Exception {
        byte[] pdfBytes = buildSimplePdf("Alex Morgan - Senior Java Developer");

        String text = extractor.extractText(new ByteArrayInputStream(pdfBytes));

        assertThat(text).contains("Alex Morgan");
        assertThat(text).contains("Senior Java Developer");
    }

    @Test
    void throwsFriendlyExceptionForCorruptedFile() {
        InputStream garbage = new ByteArrayInputStream("not a real pdf".getBytes());

        assertThatThrownBy(() -> extractor.extractText(garbage))
                .isInstanceOf(ResumeParsingException.class);
    }

    private byte[] buildSimplePdf(String text) throws Exception {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);
            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                contentStream.beginText();
                contentStream.setFont(PDType1Font.HELVETICA, 12);
                contentStream.newLineAtOffset(50, 700);
                contentStream.showText(text);
                contentStream.endText();
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            document.save(out);
            return out.toByteArray();
        }
    }
}
