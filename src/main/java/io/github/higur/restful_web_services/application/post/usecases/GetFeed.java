package io.github.higur.restful_web_services.application.post.usecases;

import io.github.higur.restful_web_services.application.post.dtos.response.PostSummaryResponseV1;
import io.github.higur.restful_web_services.application.post.mapper.PostMapperV1;
import io.github.higur.restful_web_services.domain.post.repositories.PostRepository;
import io.github.higur.restful_web_services.domain.shared.pagination.PageRequest;
import io.github.higur.restful_web_services.domain.shared.pagination.PageResult;


public class GetFeed {
    private final PostRepository postRepository;

    public GetFeed(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    public PageResult<PostSummaryResponseV1> execute(PageRequest pageRequest) {
        var page = postRepository.findAll(pageRequest);
        var content = page.getContent().stream()
                .map(PostMapperV1::toSummaryResponse)
                .toList();
        return new PageResult<>(content, pageRequest.getPage(), pageRequest.getSize(), page.getTotalElements());
    }
}
