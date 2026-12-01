package com.ecomatrix.config;

import com.ecomatrix.service.BhashiniTranslationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.AbstractMessageSource;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;

import java.text.MessageFormat;
import java.time.Duration;
import java.util.Locale;

/**
 * Full i18n configuration for Ecomatrix.
 *
 *  1. MessageSource  – loads messages_*.properties from classpath.
 *  2. BhashiniMessageSource – wraps the above; for any missing key in a
 *     non-English locale it transparently asks the Bhashini API and caches
 *     the result so subsequent renders are instant.
 *  3. LocaleResolver – CookieLocaleResolver stores the chosen locale for 15 days.
 *  4. LocaleChangeInterceptor – listens for ?lang=hi / ?lang=mr etc.
 */
@Configuration
public class InternationalizationConfig {

    /* ------------------------------------------------------------------ */
    /* 1. Base message source (properties files)                           */
    /* ------------------------------------------------------------------ */
    @Bean("baseMessageSource")
    public ReloadableResourceBundleMessageSource baseMessageSource() {
        ReloadableResourceBundleMessageSource src = new ReloadableResourceBundleMessageSource();
        src.setBasename("classpath:messages");
        src.setDefaultEncoding("UTF-8");
        src.setFallbackToSystemLocale(false);
        src.setCacheSeconds(300);
        return src;
    }

    /* ------------------------------------------------------------------ */
    /* 2. Bhashini-backed message source                                   */
    /* ------------------------------------------------------------------ */
    @Bean("messageSource")
    public MessageSource messageSource(
            ReloadableResourceBundleMessageSource baseMessageSource,
            BhashiniTranslationService bhashini) {

        return new AbstractMessageSource() {
            @Override
            protected MessageFormat resolveCode(String code, Locale locale) {
                // Try properties file for the requested locale first
                String msg = baseMessageSource.getMessage(code, null, null, locale);
                if (msg != null) {
                    return new MessageFormat(msg, locale);
                }

                // Fall back to English properties value
                String english = baseMessageSource.getMessage(code, null, null, Locale.ENGLISH);
                if (english == null) return null;   // unknown key – Spring will show the key

                // Auto-translate via Bhashini and cache
                String translated = bhashini.translate(english, locale);
                return new MessageFormat(translated, locale);
            }
        };
    }

    /* ------------------------------------------------------------------ */
    /* 3. Bhashini service bean                                            */
    /* ------------------------------------------------------------------ */
    @Bean
    public BhashiniTranslationService bhashiniTranslationService(
            RestTemplateBuilder builder,
            @Value("${bhashini.api.key:}") String apiKey,
            @Value("${bhashini.api.url:https://dhruva-api.bhashini.gov.in/services/inference/pipeline}") String apiUrl) {
        return new BhashiniTranslationService(builder, apiKey, apiUrl);
    }

    /* ------------------------------------------------------------------ */
    /* 4. Locale resolver – cookie-based, 15-day lifetime                  */
    /* ------------------------------------------------------------------ */
    @Bean
    public LocaleResolver localeResolver() {
        CookieLocaleResolver resolver = new CookieLocaleResolver();
        resolver.setCookieName("ecomatrix-lang");
        resolver.setCookieMaxAge((int) Duration.ofDays(15).getSeconds());
        resolver.setDefaultLocale(Locale.ENGLISH);
        return resolver;
    }

    /* ------------------------------------------------------------------ */
    /* 5. Locale change interceptor – reads ?lang=xx                       */
    /* ------------------------------------------------------------------ */
    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {
        LocaleChangeInterceptor i = new LocaleChangeInterceptor();
        i.setParamName("lang");
        return i;
    }

    /* ------------------------------------------------------------------ */
    /* 6. Register interceptor in MVC                                      */
    /* ------------------------------------------------------------------ */
    @Bean
    public WebMvcConfigurer i18nMvcConfigurer(LocaleChangeInterceptor localeChangeInterceptor) {
        return new WebMvcConfigurer() {
            @Override
            public void addInterceptors(InterceptorRegistry registry) {
                registry.addInterceptor(localeChangeInterceptor);
            }
        };
    }
}
