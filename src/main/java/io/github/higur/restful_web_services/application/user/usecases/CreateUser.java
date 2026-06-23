package io.github.higur.restful_web_services.application.user.usecases;

import io.github.higur.restful_web_services.application.user.dtos.request.CreateUserRequestV1;
import io.github.higur.restful_web_services.application.user.dtos.response.UserDetailResponseV1;
import io.github.higur.restful_web_services.domain.shared.security.PasswordHasher;
import io.github.higur.restful_web_services.domain.user.entities.User;
import io.github.higur.restful_web_services.domain.user.enums.UserRole;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import io.github.higur.restful_web_services.domain.user.validators.UserValidator;
import org.springframework.security.crypto.password.PasswordEncoder;

public class CreateUser {
    private final UserRepository repository;
    private final UserValidator validator;
    private final PasswordHasher passwordHasher;

    public CreateUser(UserRepository repository, UserValidator validator, PasswordHasher passwordHasher) {
        this.repository = repository;
        this.validator = validator;
        this.passwordHasher = passwordHasher;
    }

    public UserDetailResponseV1 execute(CreateUserRequestV1 request) {
        var hashed = passwordHasher.hash(request.password());
        var user = new User(
                request.name(),
                request.email(),
                hashed,
                request.phone(),
                request.birthDate(),
                UserRole.USER,
                validator);
        var saved = repository.save(user);
        return new UserDetailResponseV1(
                saved.getId(),
                saved.getName(),
                saved.getEmail(),
                saved.getPhone(),
                saved.getBirthDate(),
                saved.getRole(),
                saved.isActive()
        );
    }
}
