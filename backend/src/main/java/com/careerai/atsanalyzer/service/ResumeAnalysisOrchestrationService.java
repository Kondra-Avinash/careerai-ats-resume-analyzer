package com.careerai.atsanalyzer.service;

import com.careerai.atsanalyzer.ai.AiAnalysisRequest;
import com.careerai.atsanalyzer.ai.AiAnalysisService;
import com.careerai.atsanalyzer.ai.AiRecommendations;
import com.careerai.atsanalyzer.analyzer.AtsAnalysisEngine;
import com.careerai.atsanalyzer.analyzer.model.AtsAnalysisResult;
import com.careerai.atsanalyzer.dto.AnalyzeResponseDto;
import com.careerai.atsanalyzer.dto.FormattingIssueDto;
import com.careerai.atsanalyzer.dto.JobDescriptionSummaryDto;
import com.careerai.atsanalyzer.dto.RecommendationDto;
import com.careerai.atsanalyzer.dto.SkillItemDto;
import com.careerai.atsanalyzer.exception.InvalidRequestException;
import com.careerai.atsanalyzer.parser.ResumeTextExtractor;
import com.careerai.atsanalyzer.parser.ResumeTextExtractorFactory;
import com.careerai.atsanalyzer.util.FileValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;

/**
 * Top-level use case: "analyze this resume against this job description".
 * Validates input, extracts resume text, runs the deterministic ATS engine,
 * optionally enriches with AI-generated commentary, and assembles the final
 * response DTO. Resume/job-description contents are never logged.
 */
@Service
public class ResumeAnalysisOrchestrationService {

    private static final Logger log = LoggerFactory.getLogger(ResumeAnalysisOrchestrationService.class);
    private static final int MIN_JOB_DESCRIPTION_LENGTH = 50;

    private static final String SCORE_DISCLAIMER =
            "This is an ATS-style compatibility score, an estimate based on common ATS and "
                    + "job-description matching practices. It is not the exact score any specific "
                    + "employer's ATS will produce -- different ATS systems use different algorithms.";

    private final ResumeTextExtractorFactory extractorFactory;
    private final AtsAnalysisEngine atsAnalysisEngine;
    private final AiAnalysisService aiAnalysisService;

    public ResumeAnalysisOrchestrationService(ResumeTextExtractorFactory extractorFactory,
                                               AtsAnalysisEngine atsAnalysisEngine,
                                               AiAnalysisService aiAnalysisService) {
        this.extractorFactory = extractorFactory;
        this.atsAnalysisEngine = atsAnalysisEngine;
        this.aiAnalysisService = aiAnalysisService;
    }

    public AnalyzeResponseDto analyze(MultipartFile resumeFile, String jobDescription) {
        FileValidationUtil.validate(resumeFile);
        validateJobDescription(jobDescription);

        String safeFilename = FileValidationUtil.sanitizeFilename(resumeFile.getOriginalFilename());
        String extension = FileValidationUtil.extractExtension(resumeFile.getOriginalFilename());
        log.info("Analyzing resume upload (filename={}, sizeBytes={})", safeFilename, resumeFile.getSize());

        String resumeText = extractText(resumeFile, extension);

        AtsAnalysisResult result = atsAnalysisEngine.analyze(resumeText, jobDescription);

        Optional<AiRecommendations> aiRecommendations = requestAiRecommendations(result, resumeText, jobDescription);

        return buildResponse(result, aiRecommendations);
    }

    private void validateJobDescription(String jobDescription) {
        if (jobDescription == null || jobDescription.isBlank()) {
            throw new InvalidRequestException("Please paste the job description before analyzing.");
        }
        if (jobDescription.trim().length() < MIN_JOB_DESCRIPTION_LENGTH) {
            throw new InvalidRequestException(
                    "The job description looks too short. Please paste the complete job description.");
        }
    }

    private String extractText(MultipartFile resumeFile, String extension) {
        ResumeTextExtractor extractor = extractorFactory.forExtension(extension);
        try (InputStream inputStream = resumeFile.getInputStream()) {
            return extractor.extractText(inputStream);
        } catch (IOException e) {
            throw new com.careerai.atsanalyzer.exception.ResumeParsingException(
                    "We couldn't read this resume. Please try uploading another PDF or DOCX file.", e);
        }
    }

    private Optional<AiRecommendations> requestAiRecommendations(AtsAnalysisResult result, String resumeText,
                                                                   String jobDescription) {
        List<String> matchedSkillNames = result.skillsAnalysis().matchedSkills().stream()
                .map(SkillItemDto::name).toList();
        List<String> missingSkillNames = result.skillsAnalysis().missingSkills().stream()
                .map(SkillItemDto::name).toList();

        AiAnalysisRequest aiRequest = new AiAnalysisRequest(
                resumeText,
                jobDescription,
                result.scores().overallScore(),
                matchedSkillNames,
                missingSkillNames,
                result.keywordAnalysis().missingKeywords(),
                result.jobDescription().targetRole()
        );
        return aiAnalysisService.generateRecommendations(aiRequest);
    }

    private AnalyzeResponseDto buildResponse(AtsAnalysisResult result, Optional<AiRecommendations> ai) {
        JobDescriptionSummaryDto jdSummary = new JobDescriptionSummaryDto(
                result.jobDescription().targetRole(),
                result.jobDescription().requiredSkills(),
                result.jobDescription().preferredSkills(),
                result.jobDescription().experienceRequirement(),
                result.jobDescription().keyResponsibilities()
        );

        List<String> structureIssues = result.structureAnalysis().missingSections().stream()
                .map(s -> "Missing section: " + s)
                .toList();

        List<FormattingIssueDto> formattingIssues = result.formattingAnalysis().issues();

        boolean aiAvailable = ai.isPresent();
        String aiSummary = ai.map(AiRecommendations::summary).orElse(null);
        List<String> aiStrengths = ai.map(AiRecommendations::strengths).orElseGet(List::of);
        List<String> aiWeaknesses = ai.map(AiRecommendations::weaknesses).orElseGet(List::of);
        List<RecommendationDto> recommendations = ai.map(AiRecommendations::recommendations)
                .orElseGet(() -> fallbackRecommendations(result));

        return new AnalyzeResponseDto(
                result.scores(),
                result.skillsAnalysis().matchedSkills(),
                result.skillsAnalysis().missingSkills(),
                result.keywordAnalysis().matchedKeywords(),
                result.keywordAnalysis().missingKeywords(),
                formattingIssues,
                structureIssues,
                jdSummary,
                result.jobTitleAnalysis().guidance(),
                aiAvailable,
                aiSummary,
                aiStrengths,
                aiWeaknesses,
                recommendations,
                SCORE_DISCLAIMER
        );
    }

    /**
     * Used only when the AI service is unavailable, so the user still gets
     * actionable, fact-based recommendations built directly from the
     * deterministic analysis rather than an empty results page.
     */
    private List<RecommendationDto> fallbackRecommendations(AtsAnalysisResult result) {
        java.util.ArrayList<RecommendationDto> recs = new java.util.ArrayList<>();

        List<String> missingRequired = result.skillsAnalysis().missingSkills().stream()
                .filter(s -> "REQUIRED".equals(s.importance()))
                .map(SkillItemDto::name)
                .toList();
        if (!missingRequired.isEmpty()) {
            recs.add(new RecommendationDto(
                    "High",
                    "The job description lists required skills not found in your resume: "
                            + String.join(", ", missingRequired) + ".",
                    "If you have hands-on experience with any of these, add them to your skills section and "
                            + "mention them in relevant experience bullets. Do not add skills you do not actually have.",
                    ""
            ));
        }

        if (!result.keywordAnalysis().missingKeywords().isEmpty()) {
            List<String> topMissing = result.keywordAnalysis().missingKeywords().stream().limit(8).toList();
            recs.add(new RecommendationDto(
                    "Medium",
                    "Several terms from the job description do not appear in your resume: "
                            + String.join(", ", topMissing) + ".",
                    "Where accurate, work these terms naturally into your experience or skills sections so an "
                            + "ATS keyword search is more likely to surface your resume.",
                    ""
            ));
        }

        if (!result.structureAnalysis().missingSections().isEmpty()) {
            recs.add(new RecommendationDto(
                    "Medium",
                    "Your resume appears to be missing these sections: "
                            + String.join(", ", result.structureAnalysis().missingSections()) + ".",
                    "Adding clearly labelled sections helps both ATS parsers and recruiters find information quickly.",
                    ""
            ));
        }

        result.experienceAnalysis().notes().forEach(note -> recs.add(new RecommendationDto(
                "Low", note, "Review this section of your resume for opportunities to add detail.", "")));

        return recs;
    }
}
