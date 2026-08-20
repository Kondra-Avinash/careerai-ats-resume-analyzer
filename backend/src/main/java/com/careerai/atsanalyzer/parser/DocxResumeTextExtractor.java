package com.careerai.atsanalyzer.parser;

import com.careerai.atsanalyzer.exception.ResumeParsingException;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;

@Component
public class DocxResumeTextExtractor implements ResumeTextExtractor {

    @Override
    public String supportedExtension() {
        return "docx";
    }

    @Override
    public String extractText(InputStream fileContent) {
        try (XWPFDocument document = new XWPFDocument(fileContent);
             XWPFWordExtractor extractor = new XWPFWordExtractor(document)) {
            String text = extractor.getText();
            if (text == null || text.isBlank()) {
                throw new ResumeParsingException(
                        "We could not extract any text from this DOCX file.");
            }
            return text;
        } catch (ResumeParsingException e) {
            throw e;
        } catch (IOException | RuntimeException e) {
            throw new ResumeParsingException("This DOCX file appears to be corrupted or unreadable.", e);
        }
    }
}
