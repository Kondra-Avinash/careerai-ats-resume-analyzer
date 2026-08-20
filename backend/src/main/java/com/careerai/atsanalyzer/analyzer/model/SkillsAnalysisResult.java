package com.careerai.atsanalyzer.analyzer.model;

import com.careerai.atsanalyzer.dto.SkillItemDto;

import java.util.List;

public record SkillsAnalysisResult(
        List<SkillItemDto> matchedSkills,
        List<SkillItemDto> missingSkills,
        int matchPercentage
) {}
