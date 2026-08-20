package com.careerai.atsanalyzer.parser;

import com.careerai.atsanalyzer.exception.InvalidFileException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Picks the right ResumeTextExtractor for a given file extension. Adding a
 * new supported file type only requires registering a new
 * ResumeTextExtractor bean — this factory discovers it automatically.
 */
@Component
public class ResumeTextExtractorFactory {

    private final Map<String, ResumeTextExtractor> extractorsByExtension;

    public ResumeTextExtractorFactory(List<ResumeTextExtractor> extractors) {
        this.extractorsByExtension = extractors.stream()
                .collect(Collectors.toMap(
                        (Function<ResumeTextExtractor, String>) e -> e.supportedExtension().toLowerCase(),
                        e -> e));
    }

    public ResumeTextExtractor forExtension(String extension) {
        ResumeTextExtractor extractor = extractorsByExtension.get(extension.toLowerCase());
        if (extractor == null) {
            throw new InvalidFileException("Please upload a PDF or DOCX file.");
        }
        return extractor;
    }
}
