package io.github.higur.restful_web_services.domain.user.entities;

import io.github.higur.restful_web_services.domain.user.enums.UserRole;
import io.github.higur.restful_web_services.domain.user.validators.UserValidator;

import java.time.LocalDate;

public class User {

    private Long id;
    private final String name;
    private final String email;
    private final String password;
    private final String phone;
    private final LocalDate birthDate;
    private final UserRole role;
    private final boolean active;

    public User(String name, String email, String password, String phone, LocalDate birthDate, UserRole role, UserValidator validator) {
        validator.validate(name, email, phone, birthDate);
        this.name = name;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.birthDate = birthDate;
        this.role = role;
        this.active = true;
    }

    private User(Long id, String name, String email, String password, String phone, LocalDate birthDate, UserRole role, boolean active) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.birthDate = birthDate;
        this.role = role;
        this.active = active;
    }

    public static User reconstitute(Long id, String name, String email, String password, String phone, LocalDate birthDate, UserRole role, boolean active) {
        return new User(id, name, email, password, phone, birthDate, role, active);
    }

    public User activate(){
        return User.reconstitute(id, name, email, password, phone, birthDate, role, true);
    }

    public User deactivate(){
        return User.reconstitute(id, name, email, password, phone, birthDate, role, false);
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getPhone() {
        return phone;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public UserRole getRole() {
        return role;
    }

    public boolean isActive() {
        return active;
    }
}
