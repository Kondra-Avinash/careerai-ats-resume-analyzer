package com.careerai.atsanalyzer.parser;

import com.careerai.atsanalyzer.exception.ResumeParsingException;

import java.io.InputStream;

/**
 * Abstraction over "turn a resume file into plain text". The rest of the
 * analysis pipeline (keyword/skills/experience/structure analyzers) only
 * ever sees the extracted plain text, never the original file format —
 * so adding a new file type later means adding one new implementation here.
 */
public interface ResumeTextExtractor {

    /** File extensions (lowercase, no dot) this extractor supports, e.g. "pdf". */
    String supportedExtension();

    /**
     * Extracts plain text from the given resume file content.
     *
     * @throws ResumeParsingException if the file is corrupted, empty, or the
     *                                 text cannot be reliably extracted.
     */
    String extractText(InputStream fileContent) throws ResumeParsingException;
}
