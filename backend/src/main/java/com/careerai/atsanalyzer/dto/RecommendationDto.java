package com.careerai.atsanalyzer.dto;

public record RecommendationDto(
        String priority,
        String issue,
        String recommendation,
        String example
) {}
