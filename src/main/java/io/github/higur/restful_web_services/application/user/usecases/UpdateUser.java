package io.github.higur.restful_web_services.application.user.usecases;

import io.github.higur.restful_web_services.application.user.dtos.request.UpdateUserRequest;
import io.github.higur.restful_web_services.application.user.dtos.response.UserResponse;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;
import io.github.higur.restful_web_services.domain.user.entities.User;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import io.github.higur.restful_web_services.domain.shared.exceptions.UserNotFoundException;
import io.github.higur.restful_web_services.domain.user.validators.UserValidator;

public class UpdateUser {

    private final UserRepository repository;
    private final UserValidator validator;
    private final MessageResolver messageResolver;

    public UpdateUser(UserRepository repository, UserValidator validator, MessageResolver messageResolver){
        this.repository = repository;
        this.validator = validator;
        this.messageResolver = messageResolver;
    }

    public UserResponse execute(Long id, UpdateUserRequest request){
        repository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id, messageResolver));

        validator.validate(request.name(), request.email(), request.birthDate());

        var updated = User.reconstitute(id, request.name(), request.email(), request.birthDate());
        var saved = repository.save(updated);
        return new UserResponse(
                saved.getId(),
                saved.getName(),
                saved.getEmail(),
                saved.getBirthDate()
        );
    }
}
