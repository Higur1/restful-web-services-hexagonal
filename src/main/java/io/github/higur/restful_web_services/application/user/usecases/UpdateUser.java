package io.github.higur.restful_web_services.application.user.usecases;

import io.github.higur.restful_web_services.application.user.dtos.request.UpdateUserRequest;
import io.github.higur.restful_web_services.application.user.dtos.response.UserResponse;
import io.github.higur.restful_web_services.domain.user.entities.User;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import io.github.higur.restful_web_services.domain.user.shared.exceptions.UserNotFoundException;

public class UpdateUser {

    private final UserRepository repository;

    public UpdateUser(UserRepository repository){
        this.repository = repository;
    }

    public UserResponse execute(Long id, UpdateUserRequest request){
        repository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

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
