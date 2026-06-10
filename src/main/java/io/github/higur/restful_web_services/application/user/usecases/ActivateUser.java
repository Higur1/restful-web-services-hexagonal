package io.github.higur.restful_web_services.application.user.usecases;

import io.github.higur.restful_web_services.application.user.dtos.response.UserDetailResponseV1;
import io.github.higur.restful_web_services.domain.shared.exceptions.UserNotFoundException;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;

public class ActivateUser {

    private final UserRepository repository;
    private final MessageResolver messageResolver;

    public ActivateUser(UserRepository repository, MessageResolver messageResolver){
        this.repository = repository;
        this.messageResolver = messageResolver;
    }

    public UserDetailResponseV1 execute(Long id){
        repository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id, messageResolver));
        repository.activate(id);
        var user = repository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id, messageResolver));
        return new UserDetailResponseV1(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                user.getBirthDate(),
                user.getRole(),
                user.isActive());
    }
}
