package com.careerai.atsanalyzer.ai;

import com.careerai.atsanalyzer.dto.RecommendationDto;

import java.util.List;

/**
 * The only content in the whole response pipeline that the AI is allowed to
 * produce. Every field here must be grounded in the resume/job description
 * text actually supplied to it -- the AI is instructed never to invent
 * skills, employers, projects, certifications, titles, achievements or
 * metrics that are not present in the source text.
 */
public record AiRecommendations(
        String summary,
        List<String> strengths,
        List<String> weaknesses,
        List<RecommendationDto> recommendations
) {}
