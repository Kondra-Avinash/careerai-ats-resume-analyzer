package com.careerai.atsanalyzer.analyzer;

import com.careerai.atsanalyzer.analyzer.model.ExperienceAnalysisResult;
import com.careerai.atsanalyzer.analyzer.model.FormattingAnalysisResult;
import com.careerai.atsanalyzer.analyzer.model.JobTitleAnalysisResult;
import com.careerai.atsanalyzer.analyzer.model.KeywordAnalysisResult;
import com.careerai.atsanalyzer.analyzer.model.SkillsAnalysisResult;
import com.careerai.atsanalyzer.analyzer.model.StructureAnalysisResult;
import com.careerai.atsanalyzer.dto.ScoreBreakdownDto;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ScoringEngineTest {

    private final ScoringEngine engine = new ScoringEngine();

    @Test
    void perfectScoresAcrossTheBoardProduceOverallOneHundred() {
        ScoreBreakdownDto result = engine.score(
                new KeywordAnalysisResult(List.of(), List.of(), 100),
                new SkillsAnalysisResult(List.of(), List.of(), 100),
                new ExperienceAnalysisResult(100, List.of()),
                new JobTitleAnalysisResult("Java Developer", 100, ""),
                new StructureAnalysisResult(100, List.of()),
                new FormattingAnalysisResult(100, List.of())
        );

        assertThat(result.overallScore()).isEqualTo(100);
    }

    @Test
    void weightsAreAppliedAsDocumented() {
        // Only keyword (25%) and skills (25%) are perfect; everything else is zero.
        // Expected overall = 25 + 25 = 50.
        ScoreBreakdownDto result = engine.score(
                new KeywordAnalysisResult(List.of(), List.of(), 100),
                new SkillsAnalysisResult(List.of(), List.of(), 100),
                new ExperienceAnalysisResult(0, List.of()),
                new JobTitleAnalysisResult("Java Developer", 0, ""),
                new StructureAnalysisResult(0, List.of()),
                new FormattingAnalysisResult(0, List.of())
        );

        assertThat(result.overallScore()).isEqualTo(50);
    }

    @Test
    void resultIsReproducibleForIdenticalInputs() {
        KeywordAnalysisResult keyword = new KeywordAnalysisResult(List.of("java"), List.of("docker"), 80);
        SkillsAnalysisResult skills = new SkillsAnalysisResult(List.of(), List.of(), 70);
        ExperienceAnalysisResult experience = new ExperienceAnalysisResult(60, List.of());
        JobTitleAnalysisResult title = new JobTitleAnalysisResult("Java Developer", 90, "");
        StructureAnalysisResult structure = new StructureAnalysisResult(85, List.of());
        FormattingAnalysisResult formatting = new FormattingAnalysisResult(95, List.of());

        ScoreBreakdownDto first = engine.score(keyword, skills, experience, title, structure, formatting);
        ScoreBreakdownDto second = engine.score(keyword, skills, experience, title, structure, formatting);

        assertThat(first).isEqualTo(second);
    }
}
