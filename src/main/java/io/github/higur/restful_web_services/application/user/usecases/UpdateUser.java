package io.github.higur.restful_web_services.application.user.usecases;

import io.github.higur.restful_web_services.application.user.dtos.request.UpdateUserRequestV1;
import io.github.higur.restful_web_services.application.user.dtos.response.UserDetailResponseV1;
import io.github.higur.restful_web_services.application.user.mapper.UserMapperV1;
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

    public UserDetailResponseV1 execute(Long id, UpdateUserRequestV1 request){
        var existing = repository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(messageResolver.resolve("post.not.found", id)));

        validator.validate(
                request.name(),
                request.email(),
                request.phone(),
                request.birthDate()
        );

        var updated = User.reconstitute(
                id,
                request.name(),
                request.email(),
                existing.getPassword(),
                request.phone(),
                request.birthDate(),
                existing.getRole(),
                existing.isActive());
        var saved = repository.save(updated);
        return UserMapperV1.toDetailResponse(saved);
    }
}
