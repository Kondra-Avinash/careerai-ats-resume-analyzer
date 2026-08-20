package com.careerai.atsanalyzer.parser;

import com.careerai.atsanalyzer.exception.ResumeParsingException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;

@Component
public class PdfResumeTextExtractor implements ResumeTextExtractor {

    @Override
    public String supportedExtension() {
        return "pdf";
    }

    @Override
    public String extractText(InputStream fileContent) {
        try (PDDocument document = PDDocument.load(fileContent)) {
            if (document.isEncrypted()) {
                throw new ResumeParsingException(
                        "This PDF is password protected. Please upload an unprotected file.");
            }
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            String text = stripper.getText(document);
            if (text == null || text.isBlank()) {
                throw new ResumeParsingException(
                        "We could not extract any text from this PDF. It may be a scanned image without a text layer.");
            }
            return text;
        } catch (ResumeParsingException e) {
            throw e;
        } catch (IOException e) {
            throw new ResumeParsingException("This PDF file appears to be corrupted or unreadable.", e);
        }
    }
}
