package io.github.higur.restful_web_services.application.user.usecases;

import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import io.github.higur.restful_web_services.domain.shared.exceptions.UserNotFoundException;

public class DeactivateUser {

    private final UserRepository repository;
    private final MessageResolver messageResolver;

    public DeactivateUser(UserRepository repository, MessageResolver messageResolver){
        this.repository = repository;
        this.messageResolver = messageResolver;
    }

    public void execute(Long id){
        var user = repository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(messageResolver.resolve("user.not.found", id)));
        repository.save(user.deactivate());
    }
}
