package com.ecomatrix.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Calls the Bhashini ULCA translation API to translate UI strings from English
 * into any supported Indian language.
 *
 * Cache: every (text, langCode) pair is cached in memory so repeated renders
 * cost zero additional HTTP calls.
 *
 * Fallback: if the API key is missing or the request fails, the original
 * English string is returned, so the UI never breaks.
 *
 * Supported language codes (BCP-47 / ISO 639-1):
 *   en, hi, mr, ta, te, kn, gu, bn, pa, ml, or, as, ur, sa
 */
@Service
public class BhashiniTranslationService {

    /* ------------------------------------------------------------------ */
    /* Bhashini ULCA endpoint – set via application.properties             */
    /* ------------------------------------------------------------------ */
    private final String apiKey;
    private final String apiUrl;
    private final RestTemplate rest;

    /** thread-safe translation cache: "text::lang" → translated string */
    private final ConcurrentHashMap<String, String> cache = new ConcurrentHashMap<>();

    public BhashiniTranslationService(
            RestTemplateBuilder builder,
            @Value("${bhashini.api.key:}") String apiKey,
            @Value("${bhashini.api.url:https://dhruva-api.bhashini.gov.in/services/inference/pipeline}") String apiUrl) {
        this.apiKey = apiKey;
        this.apiUrl = apiUrl;
        this.rest = builder
                .setConnectTimeout(Duration.ofSeconds(4))
                .setReadTimeout(Duration.ofSeconds(6))
                .build();
    }

    /**
     * Translate {@code text} from English to the given locale's language.
     * Returns the original text unchanged if the locale is English or if any
     * error occurs.
     */
    public String translate(String text, Locale locale) {
        if (text == null || text.isBlank()) return text;
        String lang = locale == null ? "en" : locale.getLanguage();
        if ("en".equals(lang)) return text;
        if (apiKey == null || apiKey.isBlank()) return text;

        return cache.computeIfAbsent(text + "::" + lang, k -> callBhashini(text, lang));
    }

    // ---------------------------------------------------------------
    // Private
    // ---------------------------------------------------------------

    private String callBhashini(String text, String targetLang) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", apiKey);

            /* Bhashini ULCA pipeline payload for NMT (Neural Machine Translation) */
            Map<String, Object> body = Map.of(
                "pipelineTasks", List.of(Map.of(
                    "taskType", "translation",
                    "config", Map.of(
                        "language", Map.of(
                            "sourceLanguage", "en",
                            "targetLanguage", targetLang
                        )
                    )
                )),
                "inputData", Map.of(
                    "input", List.of(Map.of("source", text))
                )
            );

            HttpEntity<Map<String, Object>> req = new HttpEntity<>(body, headers);
            ResponseEntity<Map> resp = rest.exchange(apiUrl, HttpMethod.POST, req, Map.class);

            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                return extractTranslation(resp.getBody(), text);
            }
        } catch (Exception ignored) {
            // Silently fall back to original text
        }
        return text;
    }

    @SuppressWarnings("unchecked")
    private String extractTranslation(Map<?, ?> body, String fallback) {
        try {
            List<?> tasks = (List<?>) body.get("pipelineResponse");
            if (tasks == null || tasks.isEmpty()) return fallback;

            Map<?, ?> firstTask = (Map<?, ?>) tasks.get(0);
            List<?> outputs = (List<?>) firstTask.get("output");
            if (outputs == null || outputs.isEmpty()) return fallback;

            Map<?, ?> first = (Map<?, ?>) outputs.get(0);
            String translated = (String) first.get("target");
            return (translated != null && !translated.isBlank()) ? translated : fallback;
        } catch (Exception e) {
            return fallback;
        }
    }
}
