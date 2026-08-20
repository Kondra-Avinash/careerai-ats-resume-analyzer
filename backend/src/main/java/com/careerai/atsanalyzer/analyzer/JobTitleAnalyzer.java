package com.careerai.atsanalyzer.analyzer;

import com.careerai.atsanalyzer.analyzer.model.JobTitleAnalysisResult;
import com.careerai.atsanalyzer.util.KeywordDictionary;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * Compares the job's target title against titles/headline language found in
 * the resume. Purely word-overlap based -- no invented claims about the
 * candidate's actual title history.
 */
@Component
public class JobTitleAnalyzer {

    public JobTitleAnalysisResult analyze(String targetRole, String resumeText) {
        if (targetRole == null || targetRole.isBlank()
                || targetRole.startsWith("Not clearly specified")) {
            return new JobTitleAnalysisResult(
                    targetRole,
                    50,
                    "The job description did not clearly state a target job title, so title relevance could not be fully evaluated.");
        }

        String normalizedResume = " " + KeywordDictionary.normalize(resumeText) + " ";
        String normalizedTitle = KeywordDictionary.normalize(targetRole);

        List<String> titleWords = Arrays.stream(normalizedTitle.split(" "))
                .filter(w -> w.length() > 2 && !KeywordDictionary.STOP_WORDS.contains(w))
                .toList();

        if (titleWords.isEmpty()) {
            return new JobTitleAnalysisResult(targetRole, 50,
                    "Could not evaluate title relevance from the parsed job title.");
        }

        long matchedWords = titleWords.stream().filter(w -> normalizedResume.contains(" " + w + " ")).count();
        int score = Math.round(100f * matchedWords / titleWords.size());

        String headline = resumeText.length() > 300 ? resumeText.substring(0, 300) : resumeText;
        boolean titleNearTop = titleWords.stream()
                .anyMatch(w -> KeywordDictionary.normalize(headline).contains(w));

        String guidance;
        if (score >= 80) {
            guidance = "Your resume's language closely matches the target role \"" + targetRole + "\".";
        } else if (score >= 40) {
            guidance = "Your resume partially reflects the target role \"" + targetRole
                    + "\". Consider making your headline or summary state a title closer to this role, if accurate.";
        } else {
            guidance = "Your resume does not clearly reflect the target role \"" + targetRole
                    + "\". If your experience genuinely matches, consider updating your resume headline to make that clearer.";
        }
        if (score >= 40 && !titleNearTop) {
            guidance += " Placing role-relevant language near the top of your resume can help both ATS parsing and recruiter skimming.";
        }

        return new JobTitleAnalysisResult(targetRole, score, guidance);
    }
}
