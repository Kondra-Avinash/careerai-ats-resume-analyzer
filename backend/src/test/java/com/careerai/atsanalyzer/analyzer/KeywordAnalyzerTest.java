package com.careerai.atsanalyzer.analyzer;

import com.careerai.atsanalyzer.analyzer.model.KeywordAnalysisResult;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class KeywordAnalyzerTest {

    private final KeywordAnalyzer analyzer = new KeywordAnalyzer();

    @Test
    void matchesKeywordsPresentInResume() {
        Set<String> jdKeywords = Set.of("java", "microservices", "leadership");
        String resume = "Experienced Java engineer who has built microservices at scale.";

        KeywordAnalysisResult result = analyzer.analyze(jdKeywords, resume);

        assertThat(result.matchedKeywords()).containsExactlyInAnyOrder("java", "microservices");
        assertThat(result.missingKeywords()).containsExactly("leadership");
        assertThat(result.matchPercentage()).isEqualTo(67);
    }

    @Test
    void emptyKeywordSetProducesZeroPercentNotDivideByZero() {
        KeywordAnalysisResult result = analyzer.analyze(Set.of(), "anything");
        assertThat(result.matchPercentage()).isZero();
        assertThat(result.matchedKeywords()).isEmpty();
    }

    @Test
    void doesNotInflateScoreFromRepeatedWords() {
        Set<String> jdKeywords = Set.of("java", "python");
        String resume = "Java java JAVA java java java java java java java java.";

        KeywordAnalysisResult result = analyzer.analyze(jdKeywords, resume);

        // "java" matches once regardless of repetition; "python" is still missing.
        assertThat(result.matchedKeywords()).containsExactly("java");
        assertThat(result.matchPercentage()).isEqualTo(50);
    }
}
