package com.careerai.atsanalyzer.analyzer;

import com.careerai.atsanalyzer.analyzer.model.JobDescriptionParseResult;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JobDescriptionParserTest {

    private final JobDescriptionParser parser = new JobDescriptionParser();

    @Test
    void splitsRequiredAndPreferredSkillsBySection() {
        String jd = """
                Senior Java Developer

                Requirements:
                - Java
                - Spring Boot
                - SQL

                Preferred:
                - Kafka
                - Docker

                Responsibilities:
                - Design and build backend services
                - Mentor junior engineers
                """;

        JobDescriptionParseResult result = parser.parse(jd);

        assertThat(result.requiredSkills()).contains("java", "spring boot", "sql");
        assertThat(result.preferredSkills()).contains("kafka", "docker");
        assertThat(result.preferredSkills()).doesNotContain("java");
        assertThat(result.keyResponsibilities()).isNotEmpty();
    }

    @Test
    void extractsExperienceRequirement() {
        String jd = "We need a backend engineer with 5+ years of experience in Java.";
        JobDescriptionParseResult result = parser.parse(jd);
        assertThat(result.experienceRequirement()).isEqualTo("5+ years");
    }

    @Test
    void fallsBackGracefullyWhenNoExperienceStated() {
        String jd = "We are looking for a great teammate who loves building software.";
        JobDescriptionParseResult result = parser.parse(jd);
        assertThat(result.experienceRequirement()).contains("Not clearly specified");
    }
}
