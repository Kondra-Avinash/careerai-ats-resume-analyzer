package com.careerai.atsanalyzer.analyzer.model;

import java.util.List;

public record ExperienceAnalysisResult(
        int score,
        List<String> notes
) {}
