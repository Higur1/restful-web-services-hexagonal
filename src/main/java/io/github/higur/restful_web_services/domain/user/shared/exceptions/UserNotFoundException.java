package io.github.higur.restful_web_services.domain.user.shared.exceptions;

public class UserNotFoundException extends DomainException{
    public UserNotFoundException(Long id){
        super("User not found with id: " + id);
    }
}
