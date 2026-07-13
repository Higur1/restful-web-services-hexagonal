package io.github.higur.restful_web_services.application.user.usecases;

import io.github.higur.restful_web_services.application.user.dtos.response.UserSummaryResponseV1;
import io.github.higur.restful_web_services.application.user.mapper.UserMapperV1;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import io.github.higur.restful_web_services.domain.shared.pagination.PageRequest;
import io.github.higur.restful_web_services.domain.shared.pagination.PageResult;

public class GetAllUsers {

    private final UserRepository repository;

    public GetAllUsers(UserRepository repository){
        this.repository = repository;
    }

    public PageResult<UserSummaryResponseV1> execute(PageRequest pageRequest){
        var page = repository.findAll(pageRequest);
        var content = page.getContent().stream()
                .map(UserMapperV1::toSummaryResponse)
                .toList();
        return new PageResult<>(content, pageRequest.getPage(), pageRequest.getSize(), page.getTotalElements());
    }
}
