package com.ecomatrix.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.time.Duration;
import java.util.Map;

/**
 * Service that fetches live biomass market prices from an external API.
 * The endpoint URL is configurable via {@code market.price.api.url} in
 * {@code application.properties}. If the request fails or the URL is not
 * provided, a static fallback map is returned so the UI never breaks.
 */
@Service
public class MarketPriceService {

    private final RestTemplate restTemplate;
    private final String apiUrl;

    public MarketPriceService(RestTemplateBuilder builder,
                             @Value("${market.price.api.url:}") String apiUrl) {
        this.apiUrl = apiUrl;
        // Configure timeout to avoid hanging the UI if the external service is slow.
        this.restTemplate = builder
                .setConnectTimeout(Duration.ofSeconds(3))
                .setReadTimeout(Duration.ofSeconds(5))
                .build();
    }

    /**
     * Retrieves price data. Returns a map with keys matching the UI expectations
     * (riceStraw, riceHusk, wheatStraw, bagasse, timestamp).
     */
    public Map<String, Object> fetchPrices() {
        if (apiUrl == null || apiUrl.isBlank()) {
            return fallback();
        }
        try {
            // Expect the external service to return a JSON object with the same keys.
            Map<String, Object> response = restTemplate.getForObject(apiUrl, Map.class);
            if (response != null && !response.isEmpty()) {
                // Ensure a timestamp exists for UI display.
                response.putIfAbsent("timestamp", java.time.Instant.now().toString());
                return response;
            }
        } catch (Exception e) {
            // In production you would log the exception; here we silently fall back.
        }
        return fallback();
    }

    private Map<String, Object> fallback() {
        return Map.of(
                "riceStraw", 8.2,
                "riceHusk", 7.5,
                "wheatStraw", 7.9,
                "bagasse", 6.8,
                "timestamp", java.time.Instant.now().toString()
        );
    }
}
