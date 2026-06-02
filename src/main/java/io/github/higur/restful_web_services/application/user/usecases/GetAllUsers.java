package io.github.higur.restful_web_services.application.user.usecases;

import io.github.higur.restful_web_services.application.user.dtos.response.UserResponseV1;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import io.github.higur.restful_web_services.domain.shared.pagination.PageRequest;
import io.github.higur.restful_web_services.domain.shared.pagination.PageResult;

public class GetAllUsers {

    private final UserRepository repository;

    public GetAllUsers(UserRepository repository){
        this.repository = repository;
    }

    public PageResult<UserResponseV1> execute(PageRequest pageRequest){
        var page = repository.findAll(pageRequest);
        var content = page.getContent().stream()
                .map(user -> new UserResponseV1(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.getPhone(),
                        user.getBirthDate(),
                        user.getRole(),
                        user.isActive()
                ))
                .toList();
        return new PageResult<>(content, page.getPage(), page.getSize(), page.getTotalElements());
    }
}
