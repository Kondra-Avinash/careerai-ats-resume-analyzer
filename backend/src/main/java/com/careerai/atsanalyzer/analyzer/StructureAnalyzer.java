package com.careerai.atsanalyzer.analyzer;

import com.careerai.atsanalyzer.analyzer.model.StructureAnalysisResult;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Checks for the presence of standard resume sections. Core sections
 * (contact, summary, skills, experience, education) drive most of the
 * score; optional sections (projects, certifications) are not penalized
 * when absent, since they may not be relevant to every candidate.
 */
@Component
public class StructureAnalyzer {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}");
    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "(\\+?\\d[\\d\\-. ()]{8,}\\d)");

    private static final Map<String, List<String>> CORE_SECTIONS = new LinkedHashMap<>();
    private static final Map<String, List<String>> OPTIONAL_SECTIONS = new LinkedHashMap<>();

    static {
        CORE_SECTIONS.put("Summary", List.of("summary", "objective", "profile"));
        CORE_SECTIONS.put("Skills", List.of("skills", "technical skills", "core competencies"));
        CORE_SECTIONS.put("Experience", List.of("experience", "work history", "employment"));
        CORE_SECTIONS.put("Education", List.of("education", "academic"));
        OPTIONAL_SECTIONS.put("Projects", List.of("projects", "personal projects"));
        OPTIONAL_SECTIONS.put("Certifications", List.of("certifications", "certificates", "licenses"));
    }

    public StructureAnalysisResult analyze(String resumeText) {
        String lower = resumeText.toLowerCase();
        List<String> missing = new ArrayList<>();

        boolean hasEmail = EMAIL_PATTERN.matcher(resumeText).find();
        boolean hasPhone = PHONE_PATTERN.matcher(resumeText).find();
        boolean hasContact = hasEmail || hasPhone;
        if (!hasContact) {
            missing.add("Contact information (email or phone number)");
        }

        int coreFound = hasContact ? 1 : 0;
        int coreTotal = CORE_SECTIONS.size() + 1; // +1 for contact info

        for (Map.Entry<String, List<String>> entry : CORE_SECTIONS.entrySet()) {
            boolean found = entry.getValue().stream().anyMatch(lower::contains);
            if (found) {
                coreFound++;
            } else {
                missing.add(entry.getKey());
            }
        }

        int optionalFound = 0;
        for (Map.Entry<String, List<String>> entry : OPTIONAL_SECTIONS.entrySet()) {
            if (entry.getValue().stream().anyMatch(lower::contains)) {
                optionalFound++;
            }
        }

        double coreScore = 80.0 * coreFound / coreTotal;
        double optionalScore = 20.0 * optionalFound / OPTIONAL_SECTIONS.size();
        int score = (int) Math.round(coreScore + optionalScore);

        return new StructureAnalysisResult(Math.min(100, score), missing);
    }
}
