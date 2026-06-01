package io.github.higur.restful_web_services.domain.user.entities;

import io.github.higur.restful_web_services.domain.user.validators.UserValidator;

import java.time.LocalDate;

public class User {

    private Long id;
    private final String name;
    private final String email;
    private final LocalDate birthDate;

    public User(String name, String email, LocalDate birthDate, UserValidator validator) {
        validator.validate(name, email, birthDate);
        this.name = name;
        this.email = email;
        this.birthDate = birthDate;
    }

    private User(Long id, String name, String email, LocalDate birthDate) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.birthDate = birthDate;
    }

    public static User reconstitute(Long id, String name, String email, LocalDate birthDate) {
        return new User(id, name, email, birthDate);
    }

    public Long getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public String getEmail() {
        return email;
    }
    public LocalDate getBirthDate() {
        return birthDate;
    }
}
