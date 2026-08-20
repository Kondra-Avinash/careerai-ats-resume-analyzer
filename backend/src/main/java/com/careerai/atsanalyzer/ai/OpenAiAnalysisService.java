package com.careerai.atsanalyzer.ai;

import com.careerai.atsanalyzer.dto.RecommendationDto;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * OpenAI-backed implementation of {@link AiAnalysisService}. The API key is
 * read only from the OPENAI_API_KEY environment variable (via
 * application.yml) -- it is never hard-coded and never sent to the
 * frontend. If the key is missing, or the call fails for any reason, this
 * service reports itself unavailable and the caller falls back to the
 * deterministic analysis alone.
 */
@Service
public class OpenAiAnalysisService implements AiAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(OpenAiAnalysisService.class);
    private static final int MAX_TEXT_CHARS = 6000;

    private final String apiKey;
    private final String model;
    private final String baseUrl;
    private final boolean aiEnabled;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public OpenAiAnalysisService(
            @Value("${app.ai.openai.api-key}") String apiKey,
            @Value("${app.ai.openai.model}") String model,
            @Value("${app.ai.openai.base-url}") String baseUrl,
            @Value("${app.ai.enabled}") boolean aiEnabled,
            @Value("${app.ai.openai.timeout-seconds}") long timeoutSeconds) {
        this.apiKey = apiKey;
        this.model = model;
        this.baseUrl = baseUrl;
        this.aiEnabled = aiEnabled;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(timeoutSeconds))
                .build();
    }

    @Override
    public boolean isAvailable() {
        return aiEnabled && apiKey != null && !apiKey.isBlank();
    }

    @Override
    public Optional<AiRecommendations> generateRecommendations(AiAnalysisRequest request) {
        if (!isAvailable()) {
            log.info("AI analysis skipped: no OPENAI_API_KEY configured or AI disabled.");
            return Optional.empty();
        }

        try {
            String requestBody = buildRequestBody(request);
            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl))
                    .timeout(Duration.ofSeconds(30))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                log.warn("OpenAI call failed with status {}", response.statusCode());
                return Optional.empty();
            }

            return parseResponse(response.body());
        } catch (Exception e) {
            // Broad catch is intentional: any AI failure must degrade gracefully,
            // never surface as an error to the end user.
            log.warn("AI analysis call failed: {}", e.getMessage());
            return Optional.empty();
        }
    }

    private String buildRequestBody(AiAnalysisRequest request) throws Exception {
        String system = """
                You are an assistant that reviews how well a resume matches a job description.
                A deterministic scoring engine has ALREADY computed the numeric scores and the
                matched/missing skill and keyword lists below -- you must not invent or change any
                numbers, skills, employers, projects, certifications, job titles, achievements, or
                metrics that are not explicitly present in the resume text provided. If something is
                missing from the resume, say that it is missing rather than assuming it exists.

                Respond with ONLY a JSON object (no markdown fences, no commentary) matching exactly:
                {
                  "summary": "2-3 sentence summary of fit",
                  "strengths": ["short strength", "..."],
                  "weaknesses": ["short weakness", "..."],
                  "recommendations": [
                    {"priority": "High|Medium|Low", "issue": "...", "recommendation": "...", "example": "..."}
                  ]
                }
                Provide 3-5 strengths, 3-5 weaknesses, and 3-6 recommendations. Recommendations must be
                specific and actionable, referencing only facts already present in the resume or the
                missing skills/keywords list -- never fabricated specifics.
                """;

        String user = "TARGET ROLE: " + safe(request.targetRole()) + "\n\n"
                + "DETERMINISTIC OVERALL SCORE: " + request.overallScore() + "/100\n\n"
                + "MATCHED SKILLS: " + String.join(", ", request.matchedSkills()) + "\n"
                + "MISSING SKILLS: " + String.join(", ", request.missingSkills()) + "\n"
                + "MISSING KEYWORDS: " + String.join(", ", request.missingKeywords()) + "\n\n"
                + "JOB DESCRIPTION (truncated):\n" + truncate(request.jobDescriptionText()) + "\n\n"
                + "RESUME TEXT (truncated):\n" + truncate(request.resumeText());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", model);
        body.put("temperature", 0.3);
        body.put("response_format", Map.of("type", "json_object"));
        body.put("messages", List.of(
                Map.of("role", "system", "content", system),
                Map.of("role", "user", "content", user)
        ));
        return objectMapper.writeValueAsString(body);
    }

    private Optional<AiRecommendations> parseResponse(String rawBody) {
        try {
            JsonNode root = objectMapper.readTree(rawBody);
            String content = root.path("choices").path(0).path("message").path("content").asText(null);
            if (content == null || content.isBlank()) {
                return Optional.empty();
            }
            JsonNode parsed = objectMapper.readTree(content);

            String summary = parsed.path("summary").asText("");
            List<String> strengths = toStringList(parsed.path("strengths"));
            List<String> weaknesses = toStringList(parsed.path("weaknesses"));
            List<RecommendationDto> recommendations = new ArrayList<>();
            for (JsonNode rec : parsed.path("recommendations")) {
                recommendations.add(new RecommendationDto(
                        rec.path("priority").asText("Medium"),
                        rec.path("issue").asText(""),
                        rec.path("recommendation").asText(""),
                        rec.path("example").asText("")
                ));
            }

            if (summary.isBlank() && strengths.isEmpty() && recommendations.isEmpty()) {
                return Optional.empty();
            }
            return Optional.of(new AiRecommendations(summary, strengths, weaknesses, recommendations));
        } catch (Exception e) {
            log.warn("Failed to parse AI response: {}", e.getMessage());
            return Optional.empty();
        }
    }

    private List<String> toStringList(JsonNode arrayNode) {
        List<String> result = new ArrayList<>();
        if (arrayNode.isArray()) {
            arrayNode.forEach(n -> result.add(n.asText("")));
        }
        return result;
    }

    private String truncate(String text) {
        if (text == null) return "";
        return text.length() > MAX_TEXT_CHARS ? text.substring(0, MAX_TEXT_CHARS) + "..." : text;
    }

    private String safe(String value) {
        return value == null || value.isBlank() ? "Not specified" : value;
    }
}
