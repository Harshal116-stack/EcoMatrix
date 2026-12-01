package com.ecomatrix.controller;

import com.ecomatrix.service.MarketPriceService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

/**
 * Exposes market price data for biomass residues.
 * The actual price source is configurable via {@code market.price.api.url}.
 * If the external request fails, a static fallback map is returned so the UI remains functional.
 */
@RestController
public class MarketPriceController {

    private final MarketPriceService priceService;

    public MarketPriceController(MarketPriceService priceService) {
        this.priceService = priceService;
    }

    @GetMapping("/api/market-price")
    public Map<String, Object> getPrice() {
        return priceService.fetchPrices();
    }
}
