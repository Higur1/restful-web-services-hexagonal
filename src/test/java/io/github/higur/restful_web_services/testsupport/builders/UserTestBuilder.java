package io.github.higur.restful_web_services.testsupport.builders;

import io.github.higur.restful_web_services.domain.user.entities.User;
import io.github.higur.restful_web_services.domain.user.enums.UserRole;

import java.time.LocalDate;

public class UserTestBuilder {

    private Long id = 1L;
    private String name = "John Doe";
    private String email = "John@example.com";
    private String password= "hashedPassword";
    private String phone = "+5511912345678";
    private LocalDate birthDate = LocalDate.of(1990, 1,1);
    private UserRole role = UserRole.USER;
    private boolean active = true;

    private UserTestBuilder(){}

    public static UserTestBuilder aUser(){
        return new UserTestBuilder();
    }

    public UserTestBuilder withId(Long id){
        this.id = id;
        return this;
    }

    public UserTestBuilder withName(String name){
        this.name = name;
        return this;
    }

    public UserTestBuilder withEmail(String email){
        this.email = email;
        return this;
    }

    public UserTestBuilder withPassword(String password){
        this.password = password;
        return this;
    }

    public UserTestBuilder withPhone(String phone){
        this.phone = phone;
        return this;
    }

    public UserTestBuilder withBirthDate(LocalDate birthDate){
        this.birthDate = birthDate;
        return this;
    }

    public UserTestBuilder withRole(UserRole role){
        this.role = role;
        return this;
    }

    public UserTestBuilder withActive(boolean active){
        this.active = active;
        return this;
    }

    public User build(){
        return User.reconstitute(
                id,
                name,
                email,
                password,
                phone,
                birthDate,
                role,
                active
        );
    }
}
