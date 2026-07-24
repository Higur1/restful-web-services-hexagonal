package io.github.higur.restful_web_services.domain.post.validators;

import io.github.higur.restful_web_services.domain.shared.exceptions.DomainException;
import io.github.higur.restful_web_services.domain.shared.exceptions.FieldViolation;
import io.github.higur.restful_web_services.domain.shared.exceptions.ValidationException;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;

import java.util.ArrayList;
import java.util.List;

public class PostValidator {
    private static final int MAX_CONTENT_LENGTH = 200;
    private final MessageResolver messageResolver;

    public PostValidator(MessageResolver messageResolver) {
        this.messageResolver = messageResolver;
    }

    public void validate(String content) {
        List<FieldViolation> violations = new ArrayList<>();
        collectContentViolation(content, violations);

        if(!violations.isEmpty()){
            throw new ValidationException(messageResolver.resolve("validation.failed"), violations);
        }
    }

    private void collectContentViolation(String content, List<FieldViolation> violations) {
        if (content == null || content.isBlank()) {
            violations.add(new FieldViolation("content", messageResolver.resolve("post.content.blank")));
            return;
        }
        if (content.length() > MAX_CONTENT_LENGTH) {
            violations.add(new FieldViolation("content", messageResolver.resolve("post.content.too.long")));
        }
    }
}
