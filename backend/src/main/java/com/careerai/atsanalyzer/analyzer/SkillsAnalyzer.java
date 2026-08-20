package com.careerai.atsanalyzer.analyzer;

import com.careerai.atsanalyzer.analyzer.model.SkillsAnalysisResult;
import com.careerai.atsanalyzer.dto.SkillItemDto;
import com.careerai.atsanalyzer.util.KeywordDictionary;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Compares required/preferred skills parsed from the job description against
 * skills detected in the resume text. Required skills drive the score;
 * preferred skills are reported but weighted less heavily.
 */
@Component
public class SkillsAnalyzer {

    public SkillsAnalysisResult analyze(List<String> requiredSkills, List<String> preferredSkills,
                                         String resumeText) {
        String normalizedResume = " " + KeywordDictionary.normalize(resumeText) + " ";

        List<SkillItemDto> matched = new ArrayList<>();
        List<SkillItemDto> missing = new ArrayList<>();

        for (String skill : requiredSkills) {
            if (normalizedResume.contains(" " + skill + " ")) {
                matched.add(SkillItemDto.required(skill));
            } else {
                missing.add(SkillItemDto.required(skill));
            }
        }
        for (String skill : preferredSkills) {
            if (normalizedResume.contains(" " + skill + " ")) {
                matched.add(SkillItemDto.preferred(skill));
            } else {
                missing.add(SkillItemDto.preferred(skill));
            }
        }

        int totalConsidered = requiredSkills.size() + preferredSkills.size();
        int matchedRequired = (int) matched.stream().filter(s -> "REQUIRED".equals(s.importance())).count();
        int matchedPreferred = matched.size() - matchedRequired;

        int percentage;
        if (totalConsidered == 0) {
            percentage = 0;
        } else if (requiredSkills.isEmpty()) {
            percentage = Math.round(100f * matchedPreferred / preferredSkills.size());
        } else {
            // Required skills carry full weight, preferred skills carry half weight.
            double weightedMatched = matchedRequired + (matchedPreferred * 0.5);
            double weightedTotal = requiredSkills.size() + (preferredSkills.size() * 0.5);
            percentage = weightedTotal == 0 ? 0 : (int) Math.round(100 * weightedMatched / weightedTotal);
        }

        return new SkillsAnalysisResult(matched, missing, percentage);
    }
}
