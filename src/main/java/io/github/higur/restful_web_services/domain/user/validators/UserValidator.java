package io.github.higur.restful_web_services.domain.user.validators;

import java.time.LocalDate;
import java.time.Period;

public class UserValidator {

    private static final int MINIMUM_AGE = 18;

    public static void validate(String name, String email, LocalDate birthDate){
        validateName(name);
        validateEmail(email);
        validateBirthDate(birthDate);
    }

    private static void validateName(String name){
        if(name == null || name.isBlank()){
            throw new IllegalArgumentException("Name is required.");
        }
        if(name.length() < 2){
            throw new IllegalArgumentException("The name must have at least 2 characters.");
        }
    }

    private static void validateEmail(String email){
        if(email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required.");
        }
        if(!email.matches("^[\\\\w.+\\\\-]+@[\\\\w\\\\-]+\\\\.[a-zA-Z]{2,}$")){
            throw new IllegalArgumentException("Invalid email format.");
        }
    }

    private static void validateBirthDate(LocalDate birthDate){
        if(birthDate == null){
            throw new IllegalArgumentException("Date of birth is required.");
        }
        if(birthDate.isAfter(LocalDate.now())){
            throw new IllegalArgumentException("Date of birth cannot be in the future.");
        }
        if(Period.between(birthDate, LocalDate.now()).getYears() < MINIMUM_AGE){
            throw new IllegalArgumentException("User must be at least 18 years old.");
        }
    }
}
