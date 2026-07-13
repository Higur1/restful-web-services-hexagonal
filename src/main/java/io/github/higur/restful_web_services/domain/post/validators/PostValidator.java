package io.github.higur.restful_web_services.domain.post.validators;

import io.github.higur.restful_web_services.domain.shared.exceptions.DomainException;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;

public class PostValidator {
    private static final int MAX_CONTENT_LENGTH = 200;
    private final MessageResolver messageResolver;

    public PostValidator(MessageResolver messageResolver) {
        this.messageResolver = messageResolver;
    }

    public void validate(String content) {
        if (content == null || content.isBlank()) {
            throw new DomainException(messageResolver.resolve("post.content.blank"));
        }
        if (content.length() > MAX_CONTENT_LENGTH) {
            throw new DomainException(messageResolver.resolve("post.content.too.long"));
        }
    }
}
