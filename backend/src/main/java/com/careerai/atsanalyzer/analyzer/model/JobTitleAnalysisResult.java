package com.careerai.atsanalyzer.analyzer.model;

public record JobTitleAnalysisResult(
        String targetRole,
        int relevanceScore,
        String guidance
) {}
