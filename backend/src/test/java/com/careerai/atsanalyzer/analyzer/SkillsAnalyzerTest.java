package com.careerai.atsanalyzer.analyzer;

import com.careerai.atsanalyzer.analyzer.model.SkillsAnalysisResult;
import com.careerai.atsanalyzer.dto.SkillItemDto;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SkillsAnalyzerTest {

    private final SkillsAnalyzer analyzer = new SkillsAnalyzer();

    @Test
    void separatesMatchedAndMissingRequiredSkills() {
        List<String> required = List.of("java", "spring boot", "docker");
        List<String> preferred = List.of("kubernetes");
        String resume = "Built backend services using Java and Spring Boot for 4 years.";

        SkillsAnalysisResult result = analyzer.analyze(required, preferred, resume);

        assertThat(result.matchedSkills()).extracting(SkillItemDto::name)
                .containsExactlyInAnyOrder("java", "spring boot");
        assertThat(result.missingSkills()).extracting(SkillItemDto::name)
                .containsExactlyInAnyOrder("docker", "kubernetes");
    }

    @Test
    void handlesAliasVariantsAsMatches() {
        // "SpringBoot" (no space) in the resume should still match "spring boot" from the JD,
        // and "node" should match the JD's "node.js".
        List<String> required = List.of("spring boot", "node.js");
        String resume = "Worked with SpringBoot services and Node for backend APIs.";

        SkillsAnalysisResult result = analyzer.analyze(required, List.of(), resume);

        assertThat(result.matchedSkills()).extracting(SkillItemDto::name)
                .containsExactlyInAnyOrder("spring boot", "node.js");
        assertThat(result.missingSkills()).isEmpty();
    }

    @Test
    void noRequiredOrPreferredSkillsGivesZeroPercent() {
        SkillsAnalysisResult result = analyzer.analyze(List.of(), List.of(), "some resume text");
        assertThat(result.matchPercentage()).isZero();
    }
}
