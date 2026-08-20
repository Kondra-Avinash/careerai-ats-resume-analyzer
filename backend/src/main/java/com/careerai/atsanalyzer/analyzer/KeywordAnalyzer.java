package com.careerai.atsanalyzer.analyzer;

import com.careerai.atsanalyzer.analyzer.model.KeywordAnalysisResult;
import com.careerai.atsanalyzer.util.KeywordDictionary;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Compares the keyword set extracted from the job description against the
 * resume text. Deliberately keyword-set based (does the term appear at all)
 * rather than frequency-based, so a resume can't inflate its score by
 * repeating the same word many times.
 */
@Component
public class KeywordAnalyzer {

    public KeywordAnalysisResult analyze(Set<String> jobDescriptionKeywords, String resumeText) {
        if (jobDescriptionKeywords.isEmpty()) {
            return new KeywordAnalysisResult(List.of(), List.of(), 0);
        }

        String normalizedResume = " " + KeywordDictionary.normalize(resumeText) + " ";
        // Track which normalized resume words are present, ignoring repeat counts.
        Set<String> resumeWordSet = new LinkedHashSet<>(List.of(normalizedResume.trim().split(" ")));

        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();

        for (String keyword : jobDescriptionKeywords) {
            boolean present = keyword.contains(" ")
                    ? normalizedResume.contains(" " + keyword + " ")
                    : resumeWordSet.contains(keyword);
            if (present) {
                matched.add(keyword);
            } else {
                missing.add(keyword);
            }
        }

        int percentage = Math.round(100f * matched.size() / jobDescriptionKeywords.size());
        return new KeywordAnalysisResult(matched, missing, percentage);
    }
}
