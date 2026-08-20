package com.careerai.atsanalyzer.dto;

import java.util.List;

public record JobDescriptionSummaryDto(
        String targetRole,
        List<String> requiredSkills,
        List<String> preferredSkills,
        String experienceRequirement,
        List<String> keyResponsibilities
) {}
