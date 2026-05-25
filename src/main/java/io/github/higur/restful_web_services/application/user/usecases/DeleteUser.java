package io.github.higur.restful_web_services.application.user.usecases;

import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import jakarta.persistence.EntityNotFoundException;

public class DeleteUser {

    private final UserRepository repository;

    public DeleteUser(UserRepository repository){
        this.repository = repository;
    }

    public void execute(Long id){
        repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found."));

        repository.deleteById(id);
    }
}
