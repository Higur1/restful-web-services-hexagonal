package io.github.higur.restful_web_services.application.user.usecases;

import io.github.higur.restful_web_services.application.user.dtos.response.UserDetailResponseV1;
import io.github.higur.restful_web_services.application.user.mapper.UserMapperV1;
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
        var user = repository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(messageResolver.resolve("user.not.found", id)));
        var saved = repository.save(user.activate());
        return UserMapperV1.toDetailResponse(saved);
    }
}
