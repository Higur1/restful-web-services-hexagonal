package io.github.higur.restful_web_services.application.user.usecases;

import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import io.github.higur.restful_web_services.domain.user.shared.exceptions.UserNotFoundException;

public class DeleteUser {

    private final UserRepository repository;

    public DeleteUser(UserRepository repository){
        this.repository = repository;
    }

    public void execute(Long id){
        repository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        repository.deleteById(id);
    }
}
