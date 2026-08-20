package com.careerai.atsanalyzer.ai;

import java.util.List;

/**
 * Everything the AI service is given to work with. Deliberately passes the
 * deterministic analysis results (scores, matched/missing skills and
 * keywords) alongside the raw text, so the AI's commentary stays anchored to
 * facts the deterministic engine already established rather than free-form
 * guessing.
 */
public record AiAnalysisRequest(
        String resumeText,
        String jobDescriptionText,
        int overallScore,
        List<String> matchedSkills,
        List<String> missingSkills,
        List<String> missingKeywords,
        String targetRole
) {}
