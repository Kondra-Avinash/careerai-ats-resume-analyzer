package com.careerai.atsanalyzer.analyzer.model;

import java.util.List;
import java.util.Set;

public record JobDescriptionParseResult(
        String targetRole,
        List<String> requiredSkills,
        List<String> preferredSkills,
        String experienceRequirement,
        List<String> keyResponsibilities,
        Set<String> keywordTokens
) {}
