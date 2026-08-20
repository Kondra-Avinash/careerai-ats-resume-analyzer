package com.careerai.atsanalyzer.util;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Static reference data used by the deterministic analysis engine:
 * - stop words to ignore during keyword extraction
 * - a curated list of recognised technical/professional skills
 * - an alias table so common variants (JavaScript/Javascript, Node.js/Node,
 *   Spring Boot/SpringBoot, AWS EC2/EC2, ...) are treated as the same skill
 *   instead of silently counting as "missing".
 *
 * This is intentionally a static, auditable list rather than something an
 * LLM decides at request time — the scoring model must be reproducible.
 */
public final class KeywordDictionary {

    private KeywordDictionary() {
    }

    public static final Set<String> STOP_WORDS = Set.of(
            "a", "an", "the", "and", "or", "but", "if", "then", "so", "of", "to", "in", "on",
            "for", "with", "as", "at", "by", "from", "is", "are", "was", "were", "be", "been",
            "being", "this", "that", "these", "those", "it", "its", "into", "about", "we", "you",
            "our", "your", "their", "will", "would", "should", "can", "could", "may", "might",
            "must", "have", "has", "had", "do", "does", "did", "not", "no", "yes", "who", "which",
            "what", "when", "where", "why", "how", "all", "any", "each", "such", "than", "also",
            "etc", "including", "include", "includes", "using", "use", "used", "per", "up", "out",
            "over", "under", "job", "role", "company", "team", "work", "working", "years",
            "year", "experience", "strong", "excellent", "good", "ability", "skills", "skill",
            "knowledge", "understanding", "requirements", "required", "preferred", "responsibilities",
            "responsible", "candidate", "candidates", "applicant", "looking", "join", "opportunity"
    );

    /** Canonical, recognised technical/professional skills (lowercase). */
    public static final Set<String> KNOWN_SKILLS = Set.of(
            "java", "spring boot", "spring", "angular", "typescript", "javascript", "node.js",
            "python", "react", "vue", "c#", "c++", "go", "rust", "php", "ruby",
            "docker", "kubernetes", "aws", "azure", "gcp", "terraform", "ansible",
            "sql", "postgresql", "mysql", "mongodb", "redis", "elasticsearch", "oracle",
            "kafka", "rabbitmq", "git", "jenkins", "ci/cd", "maven", "gradle",
            "rest apis", "graphql", "microservices", "junit", "html", "css", "sass",
            "webpack", "rxjs", "ngrx", "bootstrap", "tailwind", "hibernate", "jpa",
            "oauth", "jwt", "linux", "agile", "scrum", "jira", "figma", "html5", "css3"
    );

    private static final Map<String, String> ALIASES = Map.ofEntries(
            Map.entry("js", "javascript"),
            Map.entry("node", "node.js"),
            Map.entry("nodejs", "node.js"),
            Map.entry("node js", "node.js"),
            Map.entry("springboot", "spring boot"),
            Map.entry("spring-boot", "spring boot"),
            Map.entry("ec2", "aws"),
            Map.entry("aws ec2", "aws"),
            Map.entry("s3", "aws"),
            Map.entry("rest api", "rest apis"),
            Map.entry("rest", "rest apis"),
            Map.entry("restful api", "rest apis"),
            Map.entry("restful apis", "rest apis"),
            Map.entry("postgres", "postgresql"),
            Map.entry("k8s", "kubernetes"),
            Map.entry("cicd", "ci/cd"),
            Map.entry("ci cd", "ci/cd"),
            Map.entry("continuous integration", "ci/cd"),
            Map.entry("reactjs", "react"),
            Map.entry("react.js", "react"),
            Map.entry("vuejs", "vue"),
            Map.entry("vue.js", "vue"),
            Map.entry("golang", "go"),
            Map.entry("csharp", "c#"),
            Map.entry("c sharp", "c#"),
            Map.entry("typescript js", "typescript")
    );

    private static final Pattern NON_ALNUM = Pattern.compile("[^a-z0-9#+. ]");
    private static final Pattern MULTI_SPACE = Pattern.compile(" {2,}");

    // A single combined pattern, built once, that matches any alias key as a
    // whole whitespace-delimited token/phrase (never a substring of a larger
    // token). Alternatives are ordered longest-key-first so a multi-word
    // alias like "aws ec2" wins over its shorter sub-tokens ("ec2") when
    // both would otherwise match at the same position.
    //
    // Boundaries are anchored to whitespace/string-start/string-end rather
    // than \b: \b treats "." as a delimiter, which would let a short alias
    // like "js" incorrectly match inside an already-canonical compound term
    // like "node.js" (the "." looks like a word boundary to \b even though
    // it isn't a real token separator here).
    private static final Pattern ALIAS_PATTERN = buildAliasPattern();

    private static Pattern buildAliasPattern() {
        String alternation = ALIASES.keySet().stream()
                .sorted((a, b) -> b.length() - a.length())
                .map(Pattern::quote)
                .reduce((a, b) -> a + "|" + b)
                .orElse("");
        return Pattern.compile("(?<=^|\\s)(?:" + alternation + ")(?=\\s|$)");
    }

    /**
     * Lowercases, strips punctuation noise, and rewrites known alias terms
     * (as whole whitespace-delimited words/phrases, anywhere in the text) to
     * their canonical form, so "JavaScript", "Javascript" and "JS" -- or
     * "SpringBoot" appearing anywhere inside a full resume or job
     * description -- all normalize to the same token.
     *
     * All alias substitutions are resolved in a single pass over the
     * original text (via Matcher.appendReplacement/appendTail) rather than
     * one replaceAll() call per alias. Replacing sequentially would let an
     * earlier alias's *output* be re-scanned and matched by a later,
     * unrelated alias -- e.g. "node" -> "node.js" followed by a later "js"
     * pass matching the "js" inside that freshly-produced "node.js" and
     * mangling it into "node.javascript". A single simultaneous pass over
     * the untouched input avoids that entirely.
     */
    public static String normalize(String raw) {
        if (raw == null) {
            return "";
        }
        String cleaned = raw.toLowerCase().trim();
        cleaned = cleaned.replace("_", " ");
        // Preserve meaningful punctuation used in tech terms (., #, +) but drop the rest.
        cleaned = NON_ALNUM.matcher(cleaned).replaceAll(" ");
        cleaned = MULTI_SPACE.matcher(cleaned).replaceAll(" ").trim();

        Matcher matcher = ALIAS_PATTERN.matcher(cleaned);
        StringBuilder result = new StringBuilder();
        while (matcher.find()) {
            String replacement = ALIASES.get(matcher.group());
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(result);
        cleaned = result.toString();

        return MULTI_SPACE.matcher(cleaned).replaceAll(" ").trim();
    }

    public static List<String> knownSkillsSortedByLength() {
        return KNOWN_SKILLS.stream()
                .sorted((a, b) -> b.length() - a.length())
                .toList();
    }
}
