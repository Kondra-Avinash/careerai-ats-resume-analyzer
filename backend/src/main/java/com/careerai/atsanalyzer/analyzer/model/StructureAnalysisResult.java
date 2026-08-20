package com.careerai.atsanalyzer.analyzer.model;

import java.util.List;

public record StructureAnalysisResult(
        int score,
        List<String> missingSections
) {}
