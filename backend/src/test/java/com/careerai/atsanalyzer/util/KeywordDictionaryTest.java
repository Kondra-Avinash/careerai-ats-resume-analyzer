package com.careerai.atsanalyzer.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Focused sanity checks for KeywordDictionary's static data and class
 * initialization. STOP_WORDS/KNOWN_SKILLS are built with Set.of(...), which
 * throws IllegalArgumentException for any duplicate literal -- that failure
 * happens once, at class-init time, and then surfaces everywhere else in the
 * app as an opaque NoClassDefFoundError ("Could not initialize class
 * KeywordDictionary"). This test exists so a reintroduced duplicate fails
 * here, directly, with a clear cause, instead of cascading through every
 * analyzer test that happens to touch this class.
 */
class KeywordDictionaryTest {

    @Test
    void classInitializesWithoutError() {
        // Merely referencing the class here forces static initialization.
        // If any literal in STOP_WORDS or KNOWN_SKILLS were duplicated, this
        // line -- and only this line, unambiguously -- would fail.
        assertThat(KeywordDictionary.STOP_WORDS).isNotEmpty();
        assertThat(KeywordDictionary.KNOWN_SKILLS).isNotEmpty();
    }

    @Test
    void stopWordsContainsCommonFunctionWords() {
        assertThat(KeywordDictionary.STOP_WORDS).contains("the", "and", "with", "than");
    }

    @Test
    void knownSkillsContainsExpectedCoreTechnologies() {
        assertThat(KeywordDictionary.KNOWN_SKILLS).contains(
                "java", "spring boot", "angular", "typescript", "docker", "kubernetes",
                "aws", "sql", "kafka", "git", "rest apis");
    }

    @Test
    void normalizeMapsCommonAliasesToTheirCanonicalForm() {
        assertThat(KeywordDictionary.normalize("SpringBoot")).isEqualTo("spring boot");
        assertThat(KeywordDictionary.normalize("Node")).isEqualTo("node.js");
        assertThat(KeywordDictionary.normalize("nodejs")).isEqualTo("node.js");
        assertThat(KeywordDictionary.normalize("JS")).isEqualTo("javascript");
        assertThat(KeywordDictionary.normalize("EC2")).isEqualTo("aws");
    }

    /**
     * Regression test: alias substitutions used to be applied one-alias-at-a-
     * time via repeated replaceAll() calls over the accumulating result, so
     * "node" -> "node.js" would fire first and a later "js" -> "javascript"
     * pass would then match the "js" inside that freshly-produced
     * "node.js", corrupting it into "node.javascript". Also, typing the
     * already-canonical "node.js" directly used to trigger the same
     * mis-match because \\b treats "." as a boundary character. Both must
     * now resolve to plain "node.js".
     */
    @Test
    void nodeJsVariantsAllResolveToTheSameCanonicalFormWithoutCorruption() {
        assertThat(KeywordDictionary.normalize("node.js")).isEqualTo("node.js");
        assertThat(KeywordDictionary.normalize("Node.js")).isEqualTo("node.js");
        assertThat(KeywordDictionary.normalize("node")).isEqualTo("node.js");
        assertThat(KeywordDictionary.normalize("nodejs")).isEqualTo("node.js");
        assertThat(KeywordDictionary.normalize("Node")).isEqualTo("node.js");
        assertThat(KeywordDictionary.normalize("node.js")).doesNotContain("javascript");
    }

    @Test
    void normalizeIsCaseInsensitiveAndTrimsPunctuationNoise() {
        assertThat(KeywordDictionary.normalize("  Java, Spring-Boot!  ")).isEqualTo("java spring boot");
    }

    @Test
    void normalizeHandlesNullSafely() {
        assertThat(KeywordDictionary.normalize(null)).isEqualTo("");
    }

    @Test
    void knownSkillsSortedByLengthReturnsLongestFirst() {
        var sorted = KeywordDictionary.knownSkillsSortedByLength();
        assertThat(sorted).isNotEmpty();
        for (int i = 0; i < sorted.size() - 1; i++) {
            assertThat(sorted.get(i).length()).isGreaterThanOrEqualTo(sorted.get(i + 1).length());
        }
    }
}
