package io.github.higur.restful_web_services.domain.shared.exceptions;

public class ResourceNotFoundException extends DomainException{
    public ResourceNotFoundException(String message){
        super(message);
    }
}

