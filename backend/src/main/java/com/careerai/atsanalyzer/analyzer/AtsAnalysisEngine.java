package com.careerai.atsanalyzer.analyzer;

import com.careerai.atsanalyzer.analyzer.model.AtsAnalysisResult;
import com.careerai.atsanalyzer.analyzer.model.ExperienceAnalysisResult;
import com.careerai.atsanalyzer.analyzer.model.FormattingAnalysisResult;
import com.careerai.atsanalyzer.analyzer.model.JobDescriptionParseResult;
import com.careerai.atsanalyzer.analyzer.model.JobTitleAnalysisResult;
import com.careerai.atsanalyzer.analyzer.model.KeywordAnalysisResult;
import com.careerai.atsanalyzer.analyzer.model.SkillsAnalysisResult;
import com.careerai.atsanalyzer.analyzer.model.StructureAnalysisResult;
import com.careerai.atsanalyzer.dto.ScoreBreakdownDto;
import org.springframework.stereotype.Component;

/**
 * Orchestrates the full deterministic analysis pipeline: parse the job
 * description, run every sub-analyzer against the resume text, then combine
 * the results into a single reproducible score. This is the "ATS analysis
 * engine" -- it never calls the AI service, so it works even if the AI
 * provider is unavailable.
 */
@Component
public class AtsAnalysisEngine {

    private final JobDescriptionParser jobDescriptionParser;
    private final KeywordAnalyzer keywordAnalyzer;
    private final SkillsAnalyzer skillsAnalyzer;
    private final JobTitleAnalyzer jobTitleAnalyzer;
    private final ExperienceAnalyzer experienceAnalyzer;
    private final StructureAnalyzer structureAnalyzer;
    private final FormattingAnalyzer formattingAnalyzer;
    private final ScoringEngine scoringEngine;

    public AtsAnalysisEngine(JobDescriptionParser jobDescriptionParser,
                              KeywordAnalyzer keywordAnalyzer,
                              SkillsAnalyzer skillsAnalyzer,
                              JobTitleAnalyzer jobTitleAnalyzer,
                              ExperienceAnalyzer experienceAnalyzer,
                              StructureAnalyzer structureAnalyzer,
                              FormattingAnalyzer formattingAnalyzer,
                              ScoringEngine scoringEngine) {
        this.jobDescriptionParser = jobDescriptionParser;
        this.keywordAnalyzer = keywordAnalyzer;
        this.skillsAnalyzer = skillsAnalyzer;
        this.jobTitleAnalyzer = jobTitleAnalyzer;
        this.experienceAnalyzer = experienceAnalyzer;
        this.structureAnalyzer = structureAnalyzer;
        this.formattingAnalyzer = formattingAnalyzer;
        this.scoringEngine = scoringEngine;
    }

    public AtsAnalysisResult analyze(String resumeText, String jobDescriptionText) {
        JobDescriptionParseResult jd = jobDescriptionParser.parse(jobDescriptionText);

        KeywordAnalysisResult keywordResult = keywordAnalyzer.analyze(jd.keywordTokens(), resumeText);
        SkillsAnalysisResult skillsResult = skillsAnalyzer.analyze(jd.requiredSkills(), jd.preferredSkills(), resumeText);
        JobTitleAnalysisResult titleResult = jobTitleAnalyzer.analyze(jd.targetRole(), resumeText);
        ExperienceAnalysisResult experienceResult = experienceAnalyzer.analyze(resumeText, jd.experienceRequirement());
        StructureAnalysisResult structureResult = structureAnalyzer.analyze(resumeText);
        FormattingAnalysisResult formattingResult = formattingAnalyzer.analyze(resumeText);

        ScoreBreakdownDto scores = scoringEngine.score(
                keywordResult, skillsResult, experienceResult, titleResult, structureResult, formattingResult);

        return new AtsAnalysisResult(
                jd, keywordResult, skillsResult, titleResult, experienceResult, structureResult, formattingResult, scores);
    }
}
