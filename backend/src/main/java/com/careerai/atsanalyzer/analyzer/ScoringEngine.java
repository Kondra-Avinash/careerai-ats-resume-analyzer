package com.careerai.atsanalyzer.analyzer;

import com.careerai.atsanalyzer.analyzer.model.ExperienceAnalysisResult;
import com.careerai.atsanalyzer.analyzer.model.FormattingAnalysisResult;
import com.careerai.atsanalyzer.analyzer.model.JobTitleAnalysisResult;
import com.careerai.atsanalyzer.analyzer.model.KeywordAnalysisResult;
import com.careerai.atsanalyzer.analyzer.model.SkillsAnalysisResult;
import com.careerai.atsanalyzer.analyzer.model.StructureAnalysisResult;
import com.careerai.atsanalyzer.dto.ScoreBreakdownDto;
import org.springframework.stereotype.Component;

/**
 * Combines every deterministic sub-score into the final ATS-style score.
 *
 * Documented weighting model (must stay in sync with the README):
 *   Keyword Match ........ 25%
 *   Skills Match .......... 25%
 *   Experience Relevance .. 20%
 *   Job Title Relevance ... 10%
 *   Resume Structure ...... 10%
 *   ATS Formatting ........ 10%
 *
 * The AI service never influences these numbers -- it only explains them.
 * Given the same inputs, this method always returns the same output.
 */
@Component
public class ScoringEngine {

    private static final double KEYWORD_WEIGHT = 0.25;
    private static final double SKILLS_WEIGHT = 0.25;
    private static final double EXPERIENCE_WEIGHT = 0.20;
    private static final double JOB_TITLE_WEIGHT = 0.10;
    private static final double STRUCTURE_WEIGHT = 0.10;
    private static final double FORMATTING_WEIGHT = 0.10;

    public ScoreBreakdownDto score(KeywordAnalysisResult keyword,
                                    SkillsAnalysisResult skills,
                                    ExperienceAnalysisResult experience,
                                    JobTitleAnalysisResult jobTitle,
                                    StructureAnalysisResult structure,
                                    FormattingAnalysisResult formatting) {

        double overall = keyword.matchPercentage() * KEYWORD_WEIGHT
                + skills.matchPercentage() * SKILLS_WEIGHT
                + experience.score() * EXPERIENCE_WEIGHT
                + jobTitle.relevanceScore() * JOB_TITLE_WEIGHT
                + structure.score() * STRUCTURE_WEIGHT
                + formatting.score() * FORMATTING_WEIGHT;

        return new ScoreBreakdownDto(
                (int) Math.round(overall),
                skills.matchPercentage(),
                keyword.matchPercentage(),
                experience.score(),
                jobTitle.relevanceScore(),
                structure.score(),
                formatting.score()
        );
    }
}
