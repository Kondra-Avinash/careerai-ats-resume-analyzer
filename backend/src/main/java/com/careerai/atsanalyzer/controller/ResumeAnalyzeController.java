package com.careerai.atsanalyzer.controller;

import com.careerai.atsanalyzer.dto.AnalyzeResponseDto;
import com.careerai.atsanalyzer.service.ResumeAnalysisOrchestrationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class ResumeAnalyzeController {

    private final ResumeAnalysisOrchestrationService orchestrationService;

    public ResumeAnalyzeController(ResumeAnalysisOrchestrationService orchestrationService) {
        this.orchestrationService = orchestrationService;
    }

    /**
     * Analyzes an uploaded resume against a pasted job description.
     * Multipart form fields: "resume" (file), "jobDescription" (text).
     */
    @PostMapping(value = "/api/resume/analyze", consumes = "multipart/form-data")
    public ResponseEntity<AnalyzeResponseDto> analyze(
            @RequestParam("resume") MultipartFile resume,
            @RequestParam("jobDescription") String jobDescription) {
        AnalyzeResponseDto response = orchestrationService.analyze(resume, jobDescription);
        return ResponseEntity.ok(response);
    }
}
