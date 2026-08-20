package com.careerai.atsanalyzer.ai;

import java.util.Optional;

/**
 * Abstraction over "call an LLM to turn deterministic analysis into
 * human-readable recommendations". Swapping providers later (Anthropic,
 * Azure OpenAI, a local model, ...) means adding one new implementation of
 * this interface -- nothing else in the codebase needs to change.
 *
 * Implementations must never throw for ordinary failure modes (network
 * error, timeout, malformed response, missing API key). They should return
 * Optional.empty() instead, so the deterministic ATS analysis can still be
 * returned to the user on its own.
 */
public interface AiAnalysisService {

    Optional<AiRecommendations> generateRecommendations(AiAnalysisRequest request);

    /** Whether this implementation is currently configured and able to make calls. */
    boolean isAvailable();
}
