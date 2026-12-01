package com.ecomatrix.controller;

import com.ecomatrix.service.BhashiniTranslationService;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;
import java.util.Map;

/**
 * REST endpoint used by the front-end JS to translate individual strings on
 * demand without a page reload (useful for dynamic content like toast messages
 * or calculator results).
 *
 * POST /api/translate
 * Body: { "text": "...", "targetLang": "hi" }
 * Returns: { "translated": "..." }
 */
@RestController
@RequestMapping("/api")
public class TranslationController {

    private final BhashiniTranslationService bhashini;

    public TranslationController(BhashiniTranslationService bhashini) {
        this.bhashini = bhashini;
    }

    @PostMapping("/translate")
    public Map<String, String> translate(@RequestBody Map<String, String> body) {
        String text       = body.getOrDefault("text", "");
        String targetLang = body.getOrDefault("targetLang", "en");
        Locale locale     = Locale.forLanguageTag(targetLang);
        String translated = bhashini.translate(text, locale);
        return Map.of("translated", translated);
    }
}
