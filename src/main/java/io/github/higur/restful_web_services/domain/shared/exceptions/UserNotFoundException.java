package io.github.higur.restful_web_services.domain.shared.exceptions;

import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;

public class UserNotFoundException extends DomainException{
    public UserNotFoundException(Long id, MessageResolver messageResolver){
        super(messageResolver.resolve("user.not.found", id));
    }

    public UserNotFoundException(String email, MessageResolver messageResolver){
        super(messageResolver.resolve("user.not.found.email", email));
    }
}
