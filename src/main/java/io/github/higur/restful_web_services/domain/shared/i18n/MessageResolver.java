package io.github.higur.restful_web_services.domain.shared.i18n;

public interface MessageResolver {
    String resolve(String key, Object... args);
}
