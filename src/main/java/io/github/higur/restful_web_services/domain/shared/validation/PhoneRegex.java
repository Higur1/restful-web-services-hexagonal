package io.github.higur.restful_web_services.domain.shared.validation;

import java.util.Map;

public final class PhoneRegex {
    private PhoneRegex(){}

    private static final Map<String, String> PATTERNS = Map.of(
            "pt", "^\\([0-9]{2}\\)\\s9?[0-9]{4}-[0-9]{4}$",
            "en", "^\\([0-9]{3}\\)\\s[0-9]{3}-[0-9]{4}$"
    );

    private static final String DEFAULT = PATTERNS.get("en");

    public static String forLocale(String language) {
        return PATTERNS.getOrDefault(language, DEFAULT);
    }
}
