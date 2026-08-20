package com.careerai.atsanalyzer.analyzer.model;

import com.careerai.atsanalyzer.dto.FormattingIssueDto;

import java.util.List;

public record FormattingAnalysisResult(
        int score,
        List<FormattingIssueDto> issues
) {}
