package io.github.higur.restful_web_services.application.user.usecases;

import io.github.higur.restful_web_services.application.user.dtos.response.UserResponse;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import io.github.higur.restful_web_services.domain.user.shared.pagination.PageRequest;
import io.github.higur.restful_web_services.domain.user.shared.pagination.PageResult;

import java.util.List;

public class GetAllUsers {

    private final UserRepository repository;

    public GetAllUsers(UserRepository repository){
        this.repository = repository;
    }

    public PageResult<UserResponse> execute(PageRequest pageRequest){
        var page = repository.findAll(pageRequest);
        var content = page.getContent().stream()
                .map(user -> new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getBirthDate()))
                .toList();
        return new PageResult<>(content, page.getPage(), page.getSize(), page.getTotalElements());
    }
}
