package io.github.higur.restful_web_services.application.user.usecases;

import io.github.higur.restful_web_services.application.user.dtos.response.UserResponse;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import io.github.higur.restful_web_services.domain.user.shared.exceptions.UserNotFoundException;

public class GetUserById {

    private final UserRepository repository;

    public GetUserById(UserRepository repository){
        this.repository = repository;
    }

    public UserResponse execute(Long id){
        var user = repository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getBirthDate());
    }
}
