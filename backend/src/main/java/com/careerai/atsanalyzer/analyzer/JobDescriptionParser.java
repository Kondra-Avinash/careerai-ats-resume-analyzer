package com.careerai.atsanalyzer.analyzer;

import com.careerai.atsanalyzer.analyzer.model.JobDescriptionParseResult;
import com.careerai.atsanalyzer.util.KeywordDictionary;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Extracts structure out of a raw job description: the likely target role,
 * required vs preferred skills, an experience requirement, key
 * responsibility bullets, and the general keyword set used for keyword
 * matching. Pure heuristics -- no AI call -- so results are reproducible.
 */
@Component
public class JobDescriptionParser {

    private static final Pattern EXPERIENCE_PATTERN = Pattern.compile(
            "(\\d+)\\s*(?:\\+|to|-)?\\s*(\\d+)?\\s*\\+?\\s*years?", Pattern.CASE_INSENSITIVE);

    private static final Pattern TITLE_HINT_PATTERN = Pattern.compile(
            "([A-Z][A-Za-z.#+]*(?:\\s+[A-Z][A-Za-z.#+]*){0,3}\\s+" +
                    "(?:Developer|Engineer|Architect|Manager|Analyst|Designer|Consultant|Specialist|Lead))");

    private static final List<String> PREFERRED_HEADERS = List.of(
            "preferred", "nice to have", "bonus", "good to have", "plus", "desirable");
    private static final List<String> REQUIRED_HEADERS = List.of(
            "required", "requirements", "must have", "qualifications", "what you", "you have", "you will need");
    private static final List<String> RESPONSIBILITY_HEADERS = List.of(
            "responsibilities", "what you will do", "duties", "role overview", "the role");

    public JobDescriptionParseResult parse(String jobDescription) {
        String[] lines = jobDescription.split("\\r?\\n");

        List<String> requiredSkills = new ArrayList<>();
        List<String> preferredSkills = new ArrayList<>();
        List<String> responsibilities = new ArrayList<>();

        Section currentSection = Section.NEUTRAL;

        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty()) {
                continue;
            }
            String lower = line.toLowerCase();

            Section detected = detectSectionHeader(lower);
            if (detected != null) {
                currentSection = detected;
                continue;
            }

            List<String> skillsInLine = findKnownSkills(line);
            switch (currentSection) {
                case PREFERRED -> preferredSkills.addAll(skillsInLine);
                case REQUIRED, NEUTRAL -> requiredSkills.addAll(skillsInLine);
                case RESPONSIBILITIES -> requiredSkills.addAll(skillsInLine);
            }

            if (currentSection == Section.RESPONSIBILITIES && responsibilities.size() < 6
                    && (line.startsWith("-") || line.startsWith("*") || line.startsWith("\u2022") || line.length() < 160)) {
                responsibilities.add(stripBulletMarker(line));
            }
        }

        // De-duplicate: a skill mentioned in both sections counts as required.
        Set<String> requiredSet = new LinkedHashSet<>(requiredSkills);
        List<String> preferredOnly = preferredSkills.stream()
                .filter(s -> !requiredSet.contains(s))
                .distinct()
                .toList();

        String targetRole = guessTargetRole(lines);
        String experienceRequirement = guessExperienceRequirement(jobDescription);
        Set<String> keywordTokens = extractKeywordTokens(jobDescription);

        return new JobDescriptionParseResult(
                targetRole,
                requiredSet.stream().toList(),
                preferredOnly,
                experienceRequirement,
                responsibilities,
                keywordTokens
        );
    }

    private Section detectSectionHeader(String lowerLine) {
        String stripped = lowerLine.replaceAll("[:\\-\u2022*]+$", "").trim();
        if (stripped.length() > 60) {
            return null; // headers are short lines
        }
        for (String h : PREFERRED_HEADERS) {
            if (stripped.equals(h) || stripped.startsWith(h)) return Section.PREFERRED;
        }
        for (String h : RESPONSIBILITY_HEADERS) {
            if (stripped.equals(h) || stripped.startsWith(h)) return Section.RESPONSIBILITIES;
        }
        for (String h : REQUIRED_HEADERS) {
            if (stripped.equals(h) || stripped.startsWith(h)) return Section.REQUIRED;
        }
        return null;
    }

    private List<String> findKnownSkills(String line) {
        String normalizedLine = " " + KeywordDictionary.normalize(line) + " ";
        List<String> found = new ArrayList<>();
        for (String skill : KeywordDictionary.knownSkillsSortedByLength()) {
            String needle = " " + skill + " ";
            if (normalizedLine.contains(needle)) {
                found.add(skill);
            }
        }
        return found;
    }

    private String guessTargetRole(String[] lines) {
        // Prefer an explicit "Job Title:" style line, then the first strong title match.
        for (String rawLine : lines) {
            String line = rawLine.trim();
            String lower = line.toLowerCase();
            if (lower.startsWith("job title") || lower.startsWith("position") || lower.startsWith("role:")) {
                String[] parts = line.split(":", 2);
                if (parts.length == 2 && !parts[1].isBlank()) {
                    return parts[1].trim();
                }
            }
        }
        for (String rawLine : lines) {
            Matcher m = TITLE_HINT_PATTERN.matcher(rawLine.trim());
            if (m.find()) {
                return m.group(1).trim();
            }
        }
        return "Not clearly specified in the job description";
    }

    private String guessExperienceRequirement(String jobDescription) {
        Matcher m = EXPERIENCE_PATTERN.matcher(jobDescription);
        if (m.find()) {
            String min = m.group(1);
            String max = m.group(2);
            if (max != null && !max.isBlank()) {
                return min + "-" + max + " years";
            }
            return min + "+ years";
        }
        return "Not clearly specified in the job description";
    }

    private Set<String> extractKeywordTokens(String jobDescription) {
        String normalized = KeywordDictionary.normalize(jobDescription);
        Set<String> tokens = new LinkedHashSet<>();
        for (String word : normalized.split(" ")) {
            String w = word.trim();
            if (w.length() < 3) continue;
            if (KeywordDictionary.STOP_WORDS.contains(w)) continue;
            if (w.chars().allMatch(Character::isDigit)) continue;
            tokens.add(w);
        }
        return tokens;
    }

    private String stripBulletMarker(String line) {
        return line.replaceFirst("^[-*\u2022]\\s*", "").trim();
    }

    private enum Section { NEUTRAL, REQUIRED, PREFERRED, RESPONSIBILITIES }
}
