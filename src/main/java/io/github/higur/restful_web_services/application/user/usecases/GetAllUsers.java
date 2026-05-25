package io.github.higur.restful_web_services.application.user.usecases;

import io.github.higur.restful_web_services.application.user.dtos.response.UserResponse;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;

import java.util.List;

public class GetAllUsers {

    private final UserRepository repository;

    public GetAllUsers(UserRepository repository){
        this.repository = repository;
    }

    public List<UserResponse> execute(){
        return repository.findAll().stream()
                .map(user -> new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getBirthDate()))
                .toList();
    }
}
