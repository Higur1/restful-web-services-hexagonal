package io.github.higur.restful_web_services.domain.user.validators;

import io.github.higur.restful_web_services.domain.shared.exceptions.DomainException;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;

import java.time.LocalDate;
import java.time.Period;

public class UserValidator {

    private static final int MINIMUM_AGE = 18;
    private final MessageResolver messageResolver;

    public UserValidator(MessageResolver messageResolver){
        this.messageResolver = messageResolver;
    }

    public void validate(String name, String email, LocalDate birthDate){
        validateName(name);
        validateEmail(email);
        validateBirthDate(birthDate);
    }

    private void validateName(String name){
        if(name == null || name.isBlank()){
            throw new DomainException(messageResolver.resolve("Name is required."));
        }
        if(name.length() < 2){
            throw new DomainException(messageResolver.resolve("The name must have at least 2 characters."));
        }
    }

    private void validateEmail(String email){
        if(email == null || email.isBlank()) {
            throw new DomainException(messageResolver.resolve("Email is required."));
        }
        if (!email.matches("^[\\w.+\\-]+@[\\w\\-]+\\.[a-zA-Z]{2,}$")) {
            throw new DomainException(messageResolver.resolve("Invalid email format."));
        }
    }

    private void validateBirthDate(LocalDate birthDate){
        if(birthDate == null){
            throw new DomainException(messageResolver.resolve("Date of birth is required."));
        }
        if(birthDate.isAfter(LocalDate.now())){
            throw new DomainException(messageResolver.resolve("Date of birth cannot be in the future."));
        }
        if(Period.between(birthDate, LocalDate.now()).getYears() < MINIMUM_AGE){
            throw new DomainException(messageResolver.resolve("User must be at least 18 years old."));
        }
    }
}
