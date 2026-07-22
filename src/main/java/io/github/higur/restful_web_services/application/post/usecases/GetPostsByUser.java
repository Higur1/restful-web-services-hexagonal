package io.github.higur.restful_web_services.application.post.usecases;

import io.github.higur.restful_web_services.application.post.dtos.response.PostSummaryResponseV1;
import io.github.higur.restful_web_services.application.post.mapper.PostMapperV1;
import io.github.higur.restful_web_services.domain.post.repositories.PostRepository;
import io.github.higur.restful_web_services.domain.shared.pagination.PageRequest;
import io.github.higur.restful_web_services.domain.shared.pagination.PageResult;

public class GetPostsByUser {
    private final PostRepository postRepository;

    public GetPostsByUser(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    public PageResult<PostSummaryResponseV1> execute(Long authorId, PageRequest pageRequest) {
        var page = postRepository.findByAuthorId(authorId, pageRequest);
        var content = page.getContent().stream()
                .map(PostMapperV1::toSummaryResponse)
                .toList();
        return new PageResult<>(content, pageRequest.getPage(), pageRequest.getSize(), page.getTotalElements());
    }
}
