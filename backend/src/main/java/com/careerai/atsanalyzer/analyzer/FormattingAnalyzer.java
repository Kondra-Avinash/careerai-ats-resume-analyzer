package com.careerai.atsanalyzer.analyzer;

import com.careerai.atsanalyzer.analyzer.model.FormattingAnalysisResult;
import com.careerai.atsanalyzer.dto.FormattingIssueDto;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Flags potential ATS parsing/formatting problems detectable from the
 * extracted plain text. Issues that cannot be reliably confirmed from text
 * alone (e.g. "this PDF has a two-column layout") are labelled as
 * "potential" / certain=false rather than stated as fact.
 */
@Component
public class FormattingAnalyzer {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}");
    private static final Pattern SPECIAL_CHAR = Pattern.compile("[^a-zA-Z0-9\\s.,;:()/\\-@]");
    private static final Pattern MULTI_SPACE_RUN = Pattern.compile(" {4,}");

    public FormattingAnalysisResult analyze(String resumeText) {
        List<FormattingIssueDto> issues = new ArrayList<>();
        int penalty = 0;

        int wordCount = resumeText.trim().isEmpty() ? 0 : resumeText.trim().split("\\s+").length;
        if (wordCount < 120) {
            issues.add(new FormattingIssueDto(
                    "The resume content is very short (" + wordCount + " words). "
                            + "ATS systems and recruiters may not have enough content to evaluate.",
                    "HIGH", true));
            penalty += 30;
        }

        if (!EMAIL_PATTERN.matcher(resumeText).find()) {
            issues.add(new FormattingIssueDto(
                    "No email address was detected in the resume text.",
                    "HIGH", true));
            penalty += 20;
        }

        long specialCharCount = SPECIAL_CHAR.matcher(resumeText).results().count();
        double specialCharRatio = resumeText.isEmpty() ? 0 : (double) specialCharCount / resumeText.length();
        if (specialCharRatio > 0.08) {
            issues.add(new FormattingIssueDto(
                    "Potential ATS concern: an unusually high number of special characters was detected, "
                            + "which can sometimes indicate complex formatting that confuses ATS parsers.",
                    "MEDIUM", false));
            penalty += 10;
        }

        if (MULTI_SPACE_RUN.matcher(resumeText).find()) {
            issues.add(new FormattingIssueDto(
                    "Potential ATS concern: large gaps of whitespace were detected in the extracted text, "
                            + "which can happen with multi-column layouts or tables that some ATS parsers struggle to read in order.",
                    "MEDIUM", false));
            penalty += 10;
        }

        List<String> lines = List.of(resumeText.split("\\r?\\n"));
        long repeatedLineCount = lines.stream()
                .filter(l -> l.trim().length() > 15)
                .collect(java.util.stream.Collectors.groupingBy(String::trim, java.util.stream.Collectors.counting()))
                .values().stream().filter(c -> c > 3).count();
        if (repeatedLineCount > 0) {
            issues.add(new FormattingIssueDto(
                    "Potential ATS concern: repeated lines of text were detected, which may indicate a "
                            + "header/footer being duplicated on every page during text extraction.",
                    "LOW", false));
            penalty += 5;
        }

        int score = Math.max(0, 100 - penalty);
        return new FormattingAnalysisResult(score, issues);
    }
}
