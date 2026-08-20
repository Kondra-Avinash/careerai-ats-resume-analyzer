package com.careerai.atsanalyzer.analyzer;

import com.careerai.atsanalyzer.analyzer.model.ExperienceAnalysisResult;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Looks for concrete, textual evidence of relevant experience: stated years
 * of experience, an experience section, and quantifiable achievements.
 * Never infers or invents experience the resume text does not contain.
 */
@Component
public class ExperienceAnalyzer {

    private static final Pattern YEARS_PATTERN = Pattern.compile(
            "(\\d{1,2})\\+?\\s*years?", Pattern.CASE_INSENSITIVE);
    private static final Pattern REQUIRED_YEARS_PATTERN = Pattern.compile("(\\d{1,2})");
    private static final Pattern QUANTIFIED_ACHIEVEMENT = Pattern.compile(
            "\\d+(\\.\\d+)?\\s*(%|percent|x\\b|k\\b|million|users|customers|requests|ms\\b)",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern EXPERIENCE_HEADER = Pattern.compile(
            "(?im)^\\s*(work experience|professional experience|experience)\\s*$");

    public ExperienceAnalysisResult analyze(String resumeText, String experienceRequirement) {
        List<String> notes = new ArrayList<>();
        int score = 0;

        boolean hasExperienceSection = EXPERIENCE_HEADER.matcher(resumeText).find()
                || resumeText.toLowerCase().contains("experience");
        if (hasExperienceSection) {
            score += 30;
            notes.add("An experience section was detected in the resume.");
        } else {
            notes.add("No clear experience section heading was detected. Consider adding one.");
        }

        Integer resumeYears = extractMaxYears(resumeText);
        Integer requiredYears = extractRequiredYears(experienceRequirement);

        if (resumeYears != null) {
            notes.add("The resume mentions " + resumeYears + "+ years of experience.");
            if (requiredYears == null) {
                score += 30;
            } else if (resumeYears >= requiredYears) {
                score += 40;
                notes.add("This meets the job description's stated experience requirement of "
                        + experienceRequirement + ".");
            } else {
                int partial = Math.max(0, 40 - (requiredYears - resumeYears) * 10);
                score += partial;
                notes.add("This is below the job description's stated requirement of "
                        + experienceRequirement + ".");
            }
        } else {
            notes.add("Could not find an explicit statement of years of experience in the resume.");
        }

        long quantifiedCount = QUANTIFIED_ACHIEVEMENT.matcher(resumeText).results().count();
        if (quantifiedCount >= 2) {
            score += 30;
            notes.add("The resume includes measurable, quantified achievements, which strengthens impact.");
        } else if (quantifiedCount == 1) {
            score += 15;
            notes.add("Only one quantified achievement was found. Adding measurable outcomes (%, counts, time saved) can strengthen the resume.");
        } else {
            notes.add("No quantified achievements (numbers, percentages) were found. Consider adding measurable results where accurate.");
        }

        return new ExperienceAnalysisResult(Math.min(100, score), notes);
    }

    private Integer extractMaxYears(String text) {
        Matcher m = YEARS_PATTERN.matcher(text);
        Integer max = null;
        while (m.find()) {
            int value = Integer.parseInt(m.group(1));
            if (value > 0 && value <= 50 && (max == null || value > max)) {
                max = value;
            }
        }
        return max;
    }

    private Integer extractRequiredYears(String experienceRequirement) {
        if (experienceRequirement == null || experienceRequirement.startsWith("Not clearly")) {
            return null;
        }
        Matcher m = REQUIRED_YEARS_PATTERN.matcher(experienceRequirement);
        if (m.find()) {
            return Integer.parseInt(m.group(1));
        }
        return null;
    }
}
