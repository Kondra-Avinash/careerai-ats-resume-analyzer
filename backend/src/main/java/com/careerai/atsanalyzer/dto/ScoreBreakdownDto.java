package com.careerai.atsanalyzer.dto;

public record ScoreBreakdownDto(
        int overallScore,
        int skillsMatch,
        int keywordMatch,
        int experienceMatch,
        int jobTitleMatch,
        int structureScore,
        int formattingScore
) {}
