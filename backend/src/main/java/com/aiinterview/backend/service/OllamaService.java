
package com.aiinterview.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class OllamaService {

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${gemini.api.key}")
    private String apiKey;

    private static final String GEMINI_URL =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.8-flash:generateContent";

    public String generateResponse(String prompt) {

        Map<String, Object> part = Map.of("text", prompt);
        Map<String, Object> content = Map.of(
            "parts", List.of(part)
        );

        Map<String, Object> request = Map.of(
            "contents", List.of(content)
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-goog-api-key", apiKey);

        HttpEntity<Map<String, Object>> entity =
            new HttpEntity<>(request, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(
            GEMINI_URL,
            entity,
            Map.class
        );

        if (response.getBody() == null) {
            throw new RuntimeException("Gemini returned an empty response");
        }

        Map body = response.getBody();
        List candidates = (List) body.get("candidates");

        if (candidates == null || candidates.isEmpty()) {
            throw new RuntimeException("Gemini returned no candidates");
        }

        Map candidate = (Map) candidates.get(0);
        Map responseContent = (Map) candidate.get("content");
        List parts = (List) responseContent.get("parts");

        if (parts == null || parts.isEmpty()) {
            throw new RuntimeException("Gemini returned no text");
        }

        Map firstPart = (Map) parts.get(0);
        Object result = firstPart.get("text");

        if (result == null) {
            throw new RuntimeException("Gemini returned empty text");
        }

        return result.toString();
    }
}
