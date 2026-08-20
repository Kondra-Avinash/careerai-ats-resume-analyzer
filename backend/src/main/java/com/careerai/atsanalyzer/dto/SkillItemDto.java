package com.careerai.atsanalyzer.dto;

/**
 * A single skill with its importance level (required vs preferred) as stated
 * or implied by the job description.
 */
public record SkillItemDto(String name, String importance) {
    public static SkillItemDto required(String name) {
        return new SkillItemDto(name, "REQUIRED");
    }

    public static SkillItemDto preferred(String name) {
        return new SkillItemDto(name, "PREFERRED");
    }
}
