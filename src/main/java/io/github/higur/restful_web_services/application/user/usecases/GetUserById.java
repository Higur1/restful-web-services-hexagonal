package io.github.higur.restful_web_services.application.user.usecases;

import io.github.higur.restful_web_services.application.user.dtos.response.UserDetailResponseV1;
import io.github.higur.restful_web_services.application.user.mapper.UserMapperV1;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import io.github.higur.restful_web_services.domain.shared.exceptions.UserNotFoundException;

public class GetUserById {

    private final UserRepository repository;
    private final MessageResolver messageResolver;

    public GetUserById(
            UserRepository repository,
            MessageResolver messageResolver
    ){
        this.repository = repository;
        this.messageResolver = messageResolver;
    }

    public UserDetailResponseV1 execute(Long id){
        var user = repository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(messageResolver.resolve("user.not.found", id)));
        return UserMapperV1.toDetailResponse(user);
    }
}
