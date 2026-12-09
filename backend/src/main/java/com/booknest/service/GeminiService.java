package com.booknest.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.Optional;

/**
 * Thin, isolated wrapper around the Gemini generateContent REST API.
 *
 * By design this class NEVER throws - every failure mode (missing key,
 * network error, timeout, unexpected response shape) results in
 * Optional.empty(), so the rest of the application (and BookNest AI's
 * fallback behaviour) never has to worry about Gemini crashing anything.
 */
@Service
@Slf4j
public class GeminiService {

    private final WebClient webClient;

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.model}")
    private String model;

    @Value("${gemini.api.url}")
    private String baseUrl;

    public GeminiService(WebClient webClient) {
        this.webClient = webClient;
    }

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }

    /**
     * Sends a prompt to Gemini and returns its plain-text reply, or empty on
     * any failure (including "not configured").
     */
    public Optional<String> generateReply(String prompt) {
        if (!isConfigured()) {
            log.info("GEMINI_API_KEY not set - skipping Gemini call and using fallback response.");
            return Optional.empty();
        }

        try {
            ObjectNode part = JsonNodeFactory.instance.objectNode();
            part.put("text", prompt);

            ArrayNode parts = JsonNodeFactory.instance.arrayNode();
            parts.add(part);

            ObjectNode content = JsonNodeFactory.instance.objectNode();
            content.set("parts", parts);

            ArrayNode contents = JsonNodeFactory.instance.arrayNode();
            contents.add(content);

            ObjectNode requestBody = JsonNodeFactory.instance.objectNode();
            requestBody.set("contents", contents);

            String url = String.format("%s/%s:generateContent?key=%s", baseUrl, model, apiKey);

            JsonNode response = webClient.post()
                    .uri(url)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .timeout(Duration.ofSeconds(12))
                    .block();

            if (response == null) {
                return Optional.empty();
            }

            JsonNode textNode = response
                    .path("candidates").path(0)
                    .path("content").path("parts").path(0)
                    .path("text");

            if (textNode.isMissingNode() || textNode.asText().isBlank()) {
                log.warn("Gemini response did not contain usable text: {}", response);
                return Optional.empty();
            }

            return Optional.of(textNode.asText().trim());

        } catch (Exception ex) {
            // Catches WebClientResponseException, timeouts, connectivity issues, etc.
            // Intentionally broad: a Gemini outage must never take the backend down.
            log.warn("Gemini API call failed, falling back to catalogue-only response: {}", ex.getMessage());
            return Optional.empty();
        }
    }
}
