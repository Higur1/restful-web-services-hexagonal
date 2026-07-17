package io.github.higur.restful_web_services.domain.shared.exceptions;

public class PostNotFoundException extends ResourceNotFoundException {
    public PostNotFoundException(String message) {
        super(message);
    }
}
