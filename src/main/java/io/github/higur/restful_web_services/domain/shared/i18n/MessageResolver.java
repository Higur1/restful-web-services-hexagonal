package io.github.higur.restful_web_services.domain.shared.i18n;

import java.util.Locale;

public interface MessageResolver {
    String resolve(String key, Object... args);
    Locale getCurrentLocale();
}
