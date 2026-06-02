package io.github.higur.restful_web_services.domain.user.validators;

import io.github.higur.restful_web_services.domain.shared.exceptions.DomainException;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;
import io.github.higur.restful_web_services.domain.shared.validation.PhoneRegex;

import java.time.LocalDate;
import java.time.Period;

public class UserValidator {

    private static final int MINIMUM_AGE = 18;

    private final MessageResolver messageResolver;

    public UserValidator(MessageResolver messageResolver){
        this.messageResolver = messageResolver;
    }

    public void validate(String name, String email, String phone, LocalDate birthDate){
        validateName(name);
        validateEmail(email);
        validatePhone(phone);
        validateBirthDate(birthDate);
    }

    private void validateName(String name){
        if(name == null || name.isBlank()){
            throw new DomainException(messageResolver.resolve("user.name.required"));
        }
        if(name.length() < 2){
            throw new DomainException(messageResolver.resolve("user.name.min.length"));
        }
    }

    private void validateEmail(String email){
        if(email == null || email.isBlank()) {
            throw new DomainException(messageResolver.resolve("user.email.required"));
        }
        if (!email.matches("^[\\w.+\\-]+@[\\w\\-]+\\.[a-zA-Z]{2,}$")) {
            throw new DomainException(messageResolver.resolve("user.email.invalid"));
        }
    }

    private void validatePhone(String phone){
        if(phone == null || phone.isBlank()) return;
        var locale = messageResolver.getCurrentLocale();
        var regex = PhoneRegex.forLocale(locale.getLanguage());
        if(!phone.matches(regex)){
            throw new DomainException(messageResolver.resolve("user.phone.invalid"));
        }
    }

    private void validateBirthDate(LocalDate birthDate){
        if(birthDate == null){
            throw new DomainException(messageResolver.resolve("user.birthdate.required"));
        }
        if(birthDate.isAfter(LocalDate.now())){
            throw new DomainException(messageResolver.resolve("user.birthdate.future"));
        }
        if(Period.between(birthDate, LocalDate.now()).getYears() < MINIMUM_AGE){
            throw new DomainException(messageResolver.resolve("user.birthdate.min.age"));
        }
    }
}
