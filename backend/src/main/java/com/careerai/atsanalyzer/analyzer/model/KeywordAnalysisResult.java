package com.careerai.atsanalyzer.analyzer.model;

import java.util.List;

public record KeywordAnalysisResult(
        List<String> matchedKeywords,
        List<String> missingKeywords,
        int matchPercentage
) {}
