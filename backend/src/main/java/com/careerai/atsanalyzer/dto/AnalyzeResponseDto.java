package com.careerai.atsanalyzer.dto;

import java.util.List;

/**
 * Full response returned by POST /api/resume/analyze.
 *
 * Note: overallScore and every sub-score are produced by the deterministic
 * ScoringEngine, never by the AI service. The "ai*" fields are the only
 * fields the AI is allowed to populate, and only with statements grounded in
 * the resume/JD text actually supplied to it.
 */
public record AnalyzeResponseDto(
        ScoreBreakdownDto scores,

        List<SkillItemDto> matchedSkills,
        List<SkillItemDto> missingSkills,

        List<String> matchedKeywords,
        List<String> missingKeywords,

        List<FormattingIssueDto> formattingIssues,
        List<String> structureIssues,

        JobDescriptionSummaryDto jobDescriptionSummary,

        String jobTitleGuidance,

        // AI-generated, grounded-only content. Populated when the AI service
        // succeeds; null/omitted (with aiAvailable=false) when it fails, in
        // which case the deterministic fields above are still fully usable.
        boolean aiAvailable,
        String aiSummary,
        List<String> aiStrengths,
        List<String> aiWeaknesses,
        List<RecommendationDto> recommendations,

        String scoreDisclaimer
) {}
