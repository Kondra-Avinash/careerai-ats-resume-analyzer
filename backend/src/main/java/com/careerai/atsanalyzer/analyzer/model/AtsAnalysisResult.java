package com.careerai.atsanalyzer.analyzer.model;

import com.careerai.atsanalyzer.dto.ScoreBreakdownDto;

/** Aggregate result of running every deterministic sub-analyzer once. */
public record AtsAnalysisResult(
        JobDescriptionParseResult jobDescription,
        KeywordAnalysisResult keywordAnalysis,
        SkillsAnalysisResult skillsAnalysis,
        JobTitleAnalysisResult jobTitleAnalysis,
        ExperienceAnalysisResult experienceAnalysis,
        StructureAnalysisResult structureAnalysis,
        FormattingAnalysisResult formattingAnalysis,
        ScoreBreakdownDto scores
) {}
