package io.github.higur.restful_web_services.application.post.usecases;

import io.github.higur.restful_web_services.application.post.dtos.response.PostDetailResponseV1;
import io.github.higur.restful_web_services.application.post.mapper.PostMapperV1;
import io.github.higur.restful_web_services.domain.post.repositories.PostRepository;
import io.github.higur.restful_web_services.domain.shared.exceptions.DomainException;
import io.github.higur.restful_web_services.domain.shared.exceptions.PostNotFoundException;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;

public class GetPostById {
    private final PostRepository postRepository;
    private final MessageResolver messageResolver;

    public GetPostById(PostRepository postRepository, MessageResolver messageResolver) {
        this.postRepository = postRepository;
        this.messageResolver = messageResolver;
    }

    public PostDetailResponseV1 execute(Long postId) {
        var post = postRepository.findById(postId).orElseThrow(() -> new PostNotFoundException(messageResolver.resolve("post.not.found", postId)));
        return PostMapperV1.toDetailResponse(post);
    }
}
