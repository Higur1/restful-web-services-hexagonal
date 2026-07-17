package io.github.higur.restful_web_services.domain.shared.exceptions;

public class ForbiddenException extends DomainException{
    public ForbiddenException(String message) {
        super(message);
    }
}
