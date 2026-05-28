package io.github.higur.restful_web_services.application.user.usecases;

import io.github.higur.restful_web_services.application.user.dtos.request.CreateUserRequestV1;
import io.github.higur.restful_web_services.application.user.dtos.response.UserResponseV1;
import io.github.higur.restful_web_services.domain.user.entities.User;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import io.github.higur.restful_web_services.domain.user.validators.UserValidator;

public class CreateUser {
    private final UserRepository repository;
    private final UserValidator validator;

    public CreateUser(UserRepository repository, UserValidator validator){
        this.repository = repository;
        this.validator = validator;
    }

    public UserResponseV1 execute(CreateUserRequestV1 request){
        var user = new User(request.name(), request.email(), request.birthDate(), validator);
        var saved = repository.save(user);
        return new UserResponseV1(saved.getId(), saved.getName(), saved.getEmail(), saved.getBirthDate());
    }
}
